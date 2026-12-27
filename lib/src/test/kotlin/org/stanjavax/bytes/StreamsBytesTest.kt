package org.stanjavax.bytes

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream

internal class StreamsBytesTest {
    @Test
    fun readOrThrowTest() {
        val expected = Mocks.bytes(0xcd, 0x44, 0x53, 0xbc, 0xa0, 0x3d, 0xb4, 0xec, 0x59, 0xe3, 0x99, 0xd2, 0x64, 0xab, 0x51, 0x66)
        val src = ByteArrayInputStream(expected)
        val actual = ByteArray(16)
        src.readOrThrow(actual)
        Assertions.assertArrayEquals(expected, actual)
    }

    @Test
    fun readOrThrowPartsTest() {
        val expected = Mocks.bytes(0x87, 0x84, 0x74, 0x4a, 0x48, 0x25, 0x82, 0xf3, 0x61, 0x1c, 0xa5, 0x7e, 0x19, 0x28, 0x9e, 0xd2)
        val stream = ByteArrayInputStream(expected)
        val src = MockInputStream(
            onReadBytes = { _, bytes, off, len ->
                stream.read(bytes, off, kotlin.math.min(len, 3))
            },
        )
        val actual = ByteArray(16)
        src.readOrThrow(actual)
        Assertions.assertArrayEquals(expected, actual)
        Assertions.assertEquals(5, src.index)
    }
}
