package com.mohid.obd2dash.data

import com.mohid.obd2dash.data.db.DtcEventEntity
import com.mohid.obd2dash.data.db.ReadingEntity
import com.mohid.obd2dash.data.db.TripEntity
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

class AnalysisArchiveTest {
    private val start = 1_720_000_000_000L
    private val trip = TripEntity(
        id = 7, startedAt = start, endedAt = start + 3000, durationMs = 3000,
        vehicleName = "PRIVATE_CAR", vehicleIdentity = "PRIVATE_VIN", adapterName = "PRIVATE_ADDRESS",
    )

    private fun unpack(data: AnalysisData): Map<String, String> {
        val bytes = ByteArrayOutputStream()
        AnalysisArchive.write(data, bytes)
        val result = mutableMapOf<String, String>()
        ZipInputStream(bytes.toByteArray().inputStream()).use { input ->
            while (true) {
                val entry = input.nextEntry ?: break
                result[entry.name] = input.readBytes().toString(Charsets.UTF_8)
            }
        }
        assertEquals(setOf("samples.csv", "events.csv", "manifest.json"), result.keys)
        return result
    }

    @Test fun roundTripKeepsDuplicatesMissingValuesUnitsAndLateMetrics() {
        val first = ReadingEntity(
            tripId = 7, timestamp = start + 10, rpm = 1300.5f, coolantC = 90f,
            latitude = 12.123456, longitude = 32.654321, gpsSpeedKph = 47.89f,
        )
        val rows = listOf(first, first.copy(timestamp = start + 210),
            first.copy(timestamp = start + 710, rpm = Float.NaN, coolantC = null,
                extraValues = "engineLoad=25.5;PRIVATE_COLUMN=90.0"))
        val dtc = DtcEventEntity(tripId = 7, timestamp = start + 300, code = "P0300", kind = "STORED")
        val result = unpack(AnalysisData(trip, rows, listOf(dtc, dtc.copy(code = "=PRIVATE_FORMULA"))))
        val csv = result.getValue("samples.csv").trimEnd().lines()
        assertEquals("sample,elapsed_ms,rpm,speed,coolantTemp,boost,engineLoad", csv.first())
        assertEquals("0,10,1300.5,,90.0,,", csv[1])
        assertEquals("1,210,1300.5,,90.0,,", csv[2])
        assertEquals("2,710,,,,,25.5", csv[3])
        assertEquals("elapsed_ms,code,kind\n300,P0300,STORED\n", result["events.csv"])
        val manifest = JSONObject(result.getValue("manifest.json"))
        assertEquals(3, manifest.getInt("sample_count"))
        assertEquals(1, manifest.getInt("excluded_event_count"))
        assertEquals(1, manifest.getInt("excluded_channel_count"))
        assertFalse(manifest.getBoolean("raw_responses"))
        val coolant = manifest.getJSONArray("channels").getJSONObject(2)
        assertEquals("0105", coolant.getString("command"))
        assertEquals("°C", coolant.getString("unit"))
        for (secret in listOf("PRIVATE", "12.123456", "32.654321", "47.89", "172000000", "NaN")) {
            assertFalse(result.values.any { it.contains(secret) })
        }
    }

    @Test fun emptyTripContainsHeadersAndZeroCounts() {
        val files = unpack(AnalysisData(trip, emptyList(), emptyList()))
        assertEquals(1, files.getValue("samples.csv").trim().lines().size)
        assertEquals(0, JSONObject(files.getValue("manifest.json")).getInt("sample_count"))
    }

    @Test fun retainsTenThousandSavedRows() {
        val rows = List(10_000) { ReadingEntity(tripId = 7, timestamp = start + it, coolantC = 90f) }
        val csv = unpack(AnalysisData(trip, rows, emptyList())).getValue("samples.csv")
        assertEquals(10_001, csv.trimEnd().lineSequence().count())
        assertTrue(csv.endsWith("9999,9999,,,90.0,\n"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnfinishedTrips() {
        unpack(AnalysisData(trip.copy(endedAt = null), emptyList(), emptyList()))
    }
}
