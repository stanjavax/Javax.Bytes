package org.stanjavax.bytes

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.EOFException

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

    @Test
    fun readOrThrowEOFExceptionTest() {
        val buffer = Mocks.bytes(0xa9, 0xc7, 0xaa, 0xe6, 0x12, 0x50, 0x39, 0xc5, 0x02, 0x6e, 0x8b, 0xc2, 0x32, 0x47, 0x08, 0x37)
        val stream = ByteArrayInputStream(buffer)
        val src = MockInputStream(
            onReadBytes = { index, bytes, off, len ->
                if (index == 3) {
                    -1
                } else {
                    stream.read(bytes, off, kotlin.math.min(len, 3))
                }
            },
        )
        val actual = ByteArray(16) { index -> index.toByte() }
        Assertions.assertThrows(EOFException::class.java) {
            src.readOrThrow(actual)
        }
        val expected = Mocks.bytes(0xa9, 0xc7, 0xaa, 0xe6, 0x12, 0x50, 0x39, 0xc5, 0x02, 0x09, 0x0a, 0x0b, 0x0c, 0x0d, 0x0e, 0x0f)
        Assertions.assertArrayEquals(expected, actual)
        Assertions.assertEquals(3, src.index)
    }

    @Test
    fun readOrThrowBoundaryTest() {
        var src = ByteArrayInputStream(Mocks.bytes(0x3a, 0x85, 0x41, 0x4e, 0xa1))
        Assertions.assertEquals(0x3a, src.read())
        var actual = ByteArray(3) { it.toByte() }
        src.readOrThrow(actual)
        Assertions.assertArrayEquals(Mocks.bytes(0x85, 0x41, 0x4e), actual)
        Assertions.assertEquals(0xa1, src.read())
        Assertions.assertEquals(-1, src.read())
        //
        src = ByteArrayInputStream(Mocks.bytes(0x29, 0xa1, 0x34, 0xff))
        Assertions.assertEquals(0x29, src.read())
        actual = ByteArray(3) { it.toByte() }
        src.readOrThrow(actual)
        Assertions.assertArrayEquals(Mocks.bytes(0xa1, 0x34, 0xff), actual)
        Assertions.assertEquals(-1, src.read())
        //
        src = ByteArrayInputStream(Mocks.bytes(0x50, 0x9a, 0x07, 0xcd))
        actual = ByteArray(3) { it.toByte() }
        src.readOrThrow(actual)
        Assertions.assertArrayEquals(Mocks.bytes(0x50, 0x9a, 0x07), actual)
        Assertions.assertEquals(0xcd, src.read())
        Assertions.assertEquals(-1, src.read())
    }

    @Test
    fun readOrThrowNoSizeTest() {
        val src = MockInputStream(
            onRead = { _ ->
                Assertions.fail()
            },
            onReadBytes = { _, _, _, _ ->
                Assertions.fail()
            },
            onSkip = { _ ->
                Assertions.fail()
            },
        )
        src.readOrThrow(ByteArray(0))
        Assertions.assertEquals(-1, src.index)
    }

    @Test
    fun skipOrThrowTest() {
        val buffer = Mocks.bytes(0xce, 0xc7, 0xe7, 0xfc, 0x73, 0x39, 0xf5, 0xf6)
        val src = ByteArrayInputStream(buffer)
        src.skipOrThrow(size = 3)
        Assertions.assertEquals(0xfc, src.read())
        src.skipOrThrow(size = 1)
        Assertions.assertEquals(0x39, src.read())
        src.skipOrThrow(size = 2)
        Assertions.assertEquals(-1, src.read())
    }

    @Test
    fun skipOrThrowEOFExceptionTest() {
        repeat(4) { size ->
            val src = MockInputStream(
                onRead = { -1 },
                onSkip = { it },
            )
            Assertions.assertThrows(EOFException::class.java) {
                src.skipOrThrow(size = size + 1)
            }
            Assertions.assertEquals(0, src.index)
        }
    }

    @Test
    fun skipOrThrowPartsTest() {
        val buffer = Mocks.bytes(0xb0, 0xfc, 0x59, 0x7c, 0x07, 0xbb, 0x46, 0x5f, 0x23, 0x0f, 0x38, 0x3d, 0x49, 0x23, 0x00, 0xdb)
        setOf(0L, 1L, 2L, 4L).forEach { limit ->
            val stream = ByteArrayInputStream(buffer)
            val src = MockInputStream(
                onRead = { _ ->
                    stream.read()
                },
                onSkip = { size ->
                    stream.skip(kotlin.math.min(size, limit))
                },
            )
            src.skipOrThrow(size = 15)
            Assertions.assertEquals(0xdb, src.read())
            Assertions.assertEquals(-1, src.read())
        }
    }

    @Test
    fun skipOrThrowNoSizeTest() {
        val src = MockInputStream(
            onRead = { _ ->
                Assertions.fail()
            },
            onReadBytes = { _, _, _, _ ->
                Assertions.fail()
            },
            onSkip = { _ ->
                Assertions.fail()
            },
        )
        src.skipOrThrow(size = 0)
        Assertions.assertEquals(-1, src.index)
    }

    @Test
    fun skipOrThrowWrongSizeTest() {
        val src = MockInputStream(
            onRead = { _ ->
                Assertions.fail()
            },
            onReadBytes = { _, _, _, _ ->
                Assertions.fail()
            },
            onSkip = { _ ->
                Assertions.fail()
            },
        )
        setOf(Int.MIN_VALUE, -2, -1).forEach { size ->
            Assertions.assertThrows(IllegalArgumentException::class.java) {
                src.skipOrThrow(size = size)
            }
            Assertions.assertEquals(-1, src.index)
        }
    }
}
