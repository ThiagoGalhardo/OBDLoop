package com.mohid.obd2dash.data

import com.mohid.obd2dash.data.db.DtcEventEntity
import com.mohid.obd2dash.data.db.MetricPack
import com.mohid.obd2dash.data.db.ReadingEntity
import com.mohid.obd2dash.data.db.TripEntity
import com.mohid.obd2dash.obd.DerivedMetrics
import com.mohid.obd2dash.obd.PidRegistry
import com.mohid.obd2dash.obd.metricByKey
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStream
import java.io.Writer
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

internal data class AnalysisData(
    val trip: TripEntity,
    val rows: List<ReadingEntity>,
    val events: List<DtcEventEntity>,
)

/** Share only registered numeric channels, relative times and diagnostic codes. */
internal object AnalysisArchive {
    private val fixed = listOf(PidRegistry.RPM, PidRegistry.SPEED, PidRegistry.COOLANT_TEMP, DerivedMetrics.BOOST)
    private val codePattern = Regex("[PCBU][0-3][0-9A-F]{3}")
    private val categories = setOf("STORED", "PENDING", "PERMANENT")

    /** Takes ownership of the stream. No device, route or wall-clock metadata. */
    fun write(data: AnalysisData, output: OutputStream) {
        ZipOutputStream(output).use { zip ->
            require(data.trip.endedAt != null) { "Finish the trip before exporting" }
            val start = data.trip.startedAt
            val keys = sortedSetOf<String>()
            val omitted = mutableSetOf<String>()
            for (row in data.rows) {
                for (key in MetricPack.decode(row.extraValues).keys) {
                    if (metricByKey(key) == null) omitted += key
                    else if (fixed.none { it.key == key }) keys += key
                }
            }
            val channels = fixed + keys.mapNotNull { metricByKey(it) }
            val events = data.events.filter { codePattern.matches(it.code) && it.kind in categories }
            zip.entry("samples.csv") { out ->
                out.write("sample,elapsed_ms")
                for (channel in channels) out.write("," + channel.key)
                out.write("\n")
                data.rows.forEachIndexed { index, row ->
                    out.write(index.toString())
                    out.write("," + (row.timestamp - start))
                    val extras = MetricPack.decode(row.extraValues)
                    for (channel in channels) {
                        val value = when (channel.key) {
                            PidRegistry.RPM.key -> row.rpm
                            PidRegistry.SPEED.key -> row.speedKph
                            PidRegistry.COOLANT_TEMP.key -> row.coolantC
                            DerivedMetrics.BOOST.key -> row.boostKpa
                            else -> extras[channel.key]
                        }
                        out.write(",")
                        if (value != null && value.isFinite()) out.write(value.toString())
                    }
                    out.write("\n")
                }
            }
            zip.entry("events.csv") { out ->
                out.write("elapsed_ms,code,kind\n")
                for (event in events) {
                    out.write((event.timestamp - start).toString() + "," + event.code + "," + event.kind + "\n")
                }
            }
            val definitions = JSONArray()
            for (channel in channels) {
                definitions.put(JSONObject().apply {
                    put("key", channel.key)
                    put("label", channel.label)
                    put("unit", channel.unit)
                    put("source", if (channel.pid < 0) "derived" else "obd")
                    if (channel.pid >= 0) put("command", channel.command)
                })
            }
            val manifest = JSONObject().apply {
                put("schema", "obdloop.analysis.v1")
                put("time_base", "milliseconds since trip start, from stored timestamps")
                put("sample_semantics", "Saved cycle snapshots. Repeated values may be carried forward.")
                put("raw_responses", false)
                put("missing_value", "empty CSV field")
                put("duration_ms", data.trip.durationMs)
                put("sample_count", data.rows.size)
                put("event_count", events.size)
                put("excluded_event_count", data.events.size - events.size)
                put("excluded_channel_count", omitted.size)
                put("channels", definitions)
            }
            zip.entry("manifest.json") { it.write(manifest.toString(2)) }
        }
    }

    private fun ZipOutputStream.entry(name: String, block: (Writer) -> Unit) {
        putNextEntry(ZipEntry(name).apply { time = 0L })
        val writer = bufferedWriter(Charsets.UTF_8)
        block(writer)
        writer.flush()
        closeEntry()
    }
}
