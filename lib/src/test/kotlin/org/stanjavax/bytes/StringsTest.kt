package org.stanjavax.bytes

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

internal class StringsTest {
    @Test
    fun hexByteTest() {
        mapOf(
            0x42.toByte() to "42",
            0x0A.toByte() to "0a",
            (-1).toByte() to "ff",
            0.toByte() to "00",
        ).forEach { (value, expected) ->
            val actual = value.hex()
            Assertions.assertEquals(expected, actual)
        }
    }

    @Test
    fun hexByteArrayTest() {
        val bytes = byteArrayOf(0x42, 0x0A, -1, 0)
        val expected = "420aff00"
        Assertions.assertEquals(expected, bytes.hex())
    }

    @Test
    fun hexByteArrayEmptyTest() {
        val bytes = byteArrayOf()
        val expected = ""
        Assertions.assertEquals(expected, bytes.hex())
    }
}
