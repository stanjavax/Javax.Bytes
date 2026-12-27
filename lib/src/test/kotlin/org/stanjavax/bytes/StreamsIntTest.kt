package org.stanjavax.bytes

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.IOException

internal class StreamsIntTest {
    @Test
    fun writeIntTest() {
        mapOf(
            Int.MIN_VALUE to Mocks.bytes(0x80, 0x00, 0x00, 0x00),
            -1 to Mocks.bytes(0xff, 0xff, 0xff, 0xff),
            0 to Mocks.bytes(0x00, 0x00, 0x00, 0x00),
            0x017134ff to Mocks.bytes(0x01, 0x71, 0x34, 0xff),
            Int.MAX_VALUE to Mocks.bytes(0x7f, 0xff, 0xff, 0xff),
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
            val expected = IOException("index: $i")
            val dst = MockOutputStream { j, _ ->
                if (i == j) throw expected
            }
            val actual = Assertions.assertThrows(IOException::class.java) {
                dst.writeInt(42)
            }
            Assertions.assertSame(expected, actual)
            Assertions.assertEquals(i, dst.index)
        }
    }

    @Test
    fun readIntTest() {
        mapOf(
            Int.MIN_VALUE to Mocks.bytes(0x80, 0x00, 0x00, 0x00),
            -1 to Mocks.bytes(0xff, 0xff, 0xff, 0xff),
            0 to Mocks.bytes(0x00, 0x00, 0x00, 0x00),
            0x028fae73 to Mocks.bytes(0x02, 0x8f, 0xae, 0x73),
            Int.MAX_VALUE to Mocks.bytes(0x7f, 0xff, 0xff, 0xff),
        ).forEach { (expected, bytes) ->
            val src = ByteArrayInputStream(bytes)
            val actual = src.readInt()
            Assertions.assertEquals(expected, actual)
        }
    }

    @Test
    fun readIntBoundaryTest() {
        var src = ByteArrayInputStream(Mocks.bytes(0x01, 0x03, 0xaf, 0xd5, 0xa8, 0x02))
        Assertions.assertEquals(0x01, src.read())
        Assertions.assertEquals(0x03afd5a8, src.readInt())
        Assertions.assertEquals(0x02, src.read())
        //
        src = ByteArrayInputStream(Mocks.bytes(0x01, 0x04, 0xde, 0x8e, 0xa9))
        Assertions.assertEquals(0x01, src.read())
        Assertions.assertEquals(0x04de8ea9, src.readInt())
        Assertions.assertEquals(-1, src.read())
        //
        src = ByteArrayInputStream(Mocks.bytes(0x04, 0xed, 0xec, 0xea, 0x02))
        Assertions.assertEquals(0x05edecea, src.readInt())
        Assertions.assertEquals(0x02, src.read())
    }

    @Test
    fun readIntEOFExceptionTest() {
        repeat(4) { i ->
            val src = MockInputStream(
                onRead = { j ->
                    if (i == j) -1 else j
                },
            )
            Assertions.assertThrows(EOFException::class.java) {
                src.readInt()
            }
            Assertions.assertEquals(i, src.index)
        }
    }

    @Test
    fun readIntIOExceptionTest() {
        repeat(4) { i ->
            val expected = IOException("index: $i")
            val src = MockInputStream(
                onRead = { j ->
                    if (i == j) throw expected else j
                },
            )
            val actual = Assertions.assertThrows(IOException::class.java) {
                src.readInt()
            }
            Assertions.assertSame(expected, actual)
            Assertions.assertEquals(i, src.index)
        }
    }
}
