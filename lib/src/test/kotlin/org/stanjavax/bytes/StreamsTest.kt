package org.stanjavax.bytes

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.EOFException

internal class StreamsTest {
    @Test
    fun writeIntTest() {
        val dst = ByteArrayOutputStream()
        val expected = byteArrayOf(0x17, 0x18, 0x13, 0x25)
        dst.writeInt(value = 0x17181325)
        val actual = dst.toByteArray()
        Assertions.assertTrue(expected.contentEquals(actual))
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
