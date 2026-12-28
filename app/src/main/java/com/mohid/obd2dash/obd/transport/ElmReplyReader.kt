package com.mohid.obd2dash.obd.transport

import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Single-reader state for a single request. The caller owns the journal.
 * Capture each whole read before interpreting delimiters. Bytes following
 * the first prompt belong to the wire log, never to the next request.
 */
internal class ElmReplyReader(private val capture: (ByteArray) -> Unit) {
    private val body = ByteArrayOutputStream()
    var complete = false
        private set

    fun accept(buffer: ByteArray, count: Int) {
        require(count in 0..buffer.size)
        if (count == 0) return
        capture(buffer.copyOf(count))
        if (complete) return
        for (index in 0 until count) {
            val byte = buffer[index].toInt() and 0xff
            if (byte == '>'.code) {
                complete = true
                break
            }
            if (body.size() >= 65536) throw IOException("ELM reply exceeded 64 KiB")
            body.write(byte)
        }
    }

    fun text(): String = body.toString(Charsets.ISO_8859_1.name())
}
