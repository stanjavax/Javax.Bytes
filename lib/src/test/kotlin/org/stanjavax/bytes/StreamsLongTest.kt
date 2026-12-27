package org.stanjavax.bytes

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.IOException

internal class StreamsLongTest {
    @Test
    fun writeLongTest() {
        mapOf(
            Long.MIN_VALUE to Mocks.bytes(0x80, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00),
            -1L to Mocks.bytes(0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff),
            0L to Mocks.bytes(0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00),
            0x01c759332d2cc59b to Mocks.bytes(0x01, 0xc7, 0x59, 0x33, 0x2d, 0x2c, 0xc5, 0x9b),
            Long.MAX_VALUE to Mocks.bytes(0x7f, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff),
        ).forEach { (value, expected) ->
            val dst = ByteArrayOutputStream()
            dst.writeLong(value = value)
            val actual = dst.toByteArray()
            Assertions.assertArrayEquals(expected, actual)
        }
    }

    @Test
    fun writeLongErrorTest() {
        repeat(8) { i ->
            val expected = IOException("index: $i")
            val dst = MockOutputStream { j, _ ->
                if (i == j) throw expected
            }
            val actual = Assertions.assertThrows(IOException::class.java) {
                dst.writeLong(42)
            }
            Assertions.assertSame(expected, actual)
            Assertions.assertEquals(i, dst.index)
        }
    }

    @Test
    fun readLongTest() {
        mapOf(
            Long.MIN_VALUE to Mocks.bytes(0x80, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00),
            -1L to Mocks.bytes(0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff),
            0L to Mocks.bytes(0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00),
            0x021d80bdeaee22bb to Mocks.bytes(0x02, 0x1d, 0x80, 0xbd, 0xea, 0xee, 0x22, 0xbb),
            Long.MAX_VALUE to Mocks.bytes(0x7f, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff, 0xff),
        ).forEach { (expected, bytes) ->
            val src = ByteArrayInputStream(bytes)
            val actual = src.readLong()
            Assertions.assertEquals(expected, actual)
        }
    }

    @Test
    fun readLongBoundaryTest() {
        var src = ByteArrayInputStream(Mocks.bytes(0x01, 0x03, 0x69, 0xbe, 0xcb, 0x9d, 0xf3, 0x19, 0x33, 0x02))
        Assertions.assertEquals(0x01, src.read())
        Assertions.assertEquals(0x0369becb9df31933, src.readLong())
        Assertions.assertEquals(0x02, src.read())
        //
        src = ByteArrayInputStream(Mocks.bytes(0x01, 0x04, 0xf2, 0xe5, 0x14, 0xc4, 0xad, 0x4b, 0xf0))
        Assertions.assertEquals(0x01, src.read())
        Assertions.assertEquals(0x04f2e514c4ad4bf0, src.readLong())
        Assertions.assertEquals(-1, src.read())
        //
        src = ByteArrayInputStream(Mocks.bytes(0x05, 0xc2, 0x20, 0x4e, 0x5d, 0x9b, 0xc8, 0x3d, 0x02))
        Assertions.assertEquals(0x05c2204e5d9bc83d, src.readLong())
        Assertions.assertEquals(0x02, src.read())
    }

    @Test
    fun readLongEOFExceptionTest() {
        repeat(8) { i ->
            val src = MockInputStream(
                onRead = { j ->
                    if (i == j) -1 else j
                },
            )
            Assertions.assertThrows(EOFException::class.java) {
                src.readLong()
            }
            Assertions.assertEquals(i, src.index)
        }
    }

    @Test
    fun readLongIOExceptionTest() {
        repeat(8) { i ->
            val expected = IOException("index: $i")
            val src = MockInputStream(
                onRead = { j ->
                    if (i == j) throw expected else j
                },
            )
            val actual = Assertions.assertThrows(IOException::class.java) {
                src.readLong()
            }
            Assertions.assertSame(expected, actual)
            Assertions.assertEquals(i, src.index)
        }
    }
}
