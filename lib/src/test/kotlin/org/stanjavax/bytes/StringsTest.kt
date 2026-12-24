package org.stanjavax.bytes

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

internal class StringsTest {
    @Test
    fun hexTest() {
        val expected = "42"
        val actual = 0x42.toByte().hex()
        Assertions.assertEquals(expected, actual)
    }
}
