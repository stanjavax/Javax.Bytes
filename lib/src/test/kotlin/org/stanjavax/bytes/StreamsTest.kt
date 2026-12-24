package org.stanjavax.bytes

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream

internal class StreamsTest {
    @Test
    fun writeIntTest() {
        val dst = ByteArrayOutputStream()
        val expected = byteArrayOf(0x17, 0x18, 0x13, 0x25)
        dst.writeInt(value = 0x17181325)
        val actual = dst.toByteArray()
        Assertions.assertTrue(expected.contentEquals(actual))
    }
}
