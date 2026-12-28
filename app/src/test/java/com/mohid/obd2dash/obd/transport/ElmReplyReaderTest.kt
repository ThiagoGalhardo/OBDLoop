package com.mohid.obd2dash.obd.transport

import java.io.ByteArrayOutputStream
import java.io.IOException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ElmReplyReaderTest {
    @Test fun capturesTenThousandRepliesIncludingDuplicatesAndSplitPrompts() {
        val expected = ByteArrayOutputStream()
        val journal = ByteArrayOutputStream()
        val buffer = ByteArray(64)
        var complete = 0
        repeat(10_000) { index ->
            val body = if (index % 13 == 0) "NO DATA\r" else "41 05 82\r"
            val wire = (body + ">").toByteArray()
            expected.write(wire)
            val reader = ElmReplyReader { journal.write(it) }
            val split = index % wire.size
            wire.copyInto(buffer, endIndex = split)
            reader.accept(buffer, split)
            assertFalse(reader.complete)
            wire.copyInto(buffer, startIndex = split)
            reader.accept(buffer, wire.size - split)
            if (reader.complete) complete++
            assertEquals(body, reader.text())
        }
        assertEquals(10_000, complete)
        assertArrayEquals(expected.toByteArray(), journal.toByteArray())
    }

    @Test fun retainsTrailingAndLateBytesWithoutChangingFirstReply() {
        val chunks = mutableListOf<ByteArray>()
        val reader = ElmReplyReader { chunks.add(it) }
        val wire = "A>B>".toByteArray()
        reader.accept(wire, wire.size)
        wire.fill(0)
        reader.accept(byteArrayOf(-1, 0, 1), 2)
        assertTrue(reader.complete)
        assertEquals("A", reader.text())
        assertArrayEquals("A>B>".toByteArray(), chunks[0])
        assertArrayEquals(byteArrayOf(-1, 0), chunks[1])
    }

    @Test fun partialDataRemainsInspectable() {
        val reader = ElmReplyReader {}
        reader.accept("41 05".toByteArray(), 5)
        assertFalse(reader.complete)
        assertEquals("41 05", reader.text())
    }

    @Test(expected = IOException::class) fun storageFailureIsNotSilenced() {
        ElmReplyReader { throw IOException("Storage unavailable") }.accept(byteArrayOf(62), 1)
    }

    @Test fun oversizedResponseIsCapturedBeforeRejection() {
        var size = 0
        val reader = ElmReplyReader { size += it.size }
        val failure = runCatching { reader.accept(ByteArray(65537), 65537) }
        assertTrue(failure.exceptionOrNull() is IOException)
        assertEquals(65537, size)
    }
}
