package org.stanjavax.bytes

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.IOException

internal class StreamsTest {
    @Test
    fun writeIntTest() {
        mapOf(
            Int.MIN_VALUE to byteArrayOf(0x80.toByte(), 0x00, 0x00, 0x00),
            -1 to byteArrayOf(0xff.toByte(), 0xff.toByte(), 0xff.toByte(), 0xff.toByte()),
            0 to byteArrayOf(0x00, 0x00, 0x00, 0x00),
            0x17181325 to byteArrayOf(0x17, 0x18, 0x13, 0x25),
            Int.MAX_VALUE to byteArrayOf(0x7f.toByte(), 0xff.toByte(), 0xff.toByte(), 0xff.toByte()),
        ).forEach { (value, expected) ->
            val dst = ByteArrayOutputStream()
            dst.writeInt(value = value)
            val actual = dst.toByteArray()
            Assertions.assertArrayEquals(expected, actual)
        }
    }

    @Test
    fun writeIntErrorTest() {
        repeat(4) { i ->
            var writes = 0
            val expected = IOException("index: $i")
            val dst = MockOutputStream { j, _ ->
                writes++
                if (i == j) throw expected
            }
            val actual = Assertions.assertThrows(IOException::class.java) {
                dst.writeInt(42)
            }
            Assertions.assertSame(expected, actual)
            Assertions.assertEquals(i + 1, writes)
        }
    }

    @Test
    fun readIntTest() {
        val src = ByteArrayInputStream(byteArrayOf(0x17, 0x18, 0x13, 0x25))
        val expected = 0x17181325
        val actual = src.readInt()
        Assertions.assertEquals(expected, actual)
    }

    @Test
    fun readIntErrorTest() {
        val src = ByteArrayInputStream(byteArrayOf(0x17, 0x18, 0x13))
        Assertions.assertThrows(EOFException::class.java) {
            src.readInt()
        }
    }
}
