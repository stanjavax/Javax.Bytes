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
            Int.MIN_VALUE to byteArrayOf(0x80.toByte(), 0x00, 0x00, 0x00),
            -1 to byteArrayOf(0xff.toByte(), 0xff.toByte(), 0xff.toByte(), 0xff.toByte()),
            0 to byteArrayOf(0x00, 0x00, 0x00, 0x00),
            0x17181325 to byteArrayOf(0x17, 0x18, 0x13, 0x25),
            Int.MAX_VALUE to byteArrayOf(0x7f.toByte(), 0xff.toByte(), 0xff.toByte(), 0xff.toByte()),
        ).forEach { (expected, bytes) ->
            val src = ByteArrayInputStream(bytes)
            val actual = src.readInt()
            Assertions.assertEquals(expected, actual)
        }
    }

    @Test
    fun readIntBoundaryTest() {
        val expected = 0x17181325
        //
        var src = ByteArrayInputStream(byteArrayOf(0x01, 0x17, 0x18, 0x13, 0x25, 0x02))
        Assertions.assertEquals(0x01, src.read())
        Assertions.assertEquals(expected, src.readInt())
        Assertions.assertEquals(0x02, src.read())
        //
        src = ByteArrayInputStream(byteArrayOf(0x01, 0x17, 0x18, 0x13, 0x25))
        Assertions.assertEquals(0x01, src.read())
        Assertions.assertEquals(expected, src.readInt())
        Assertions.assertEquals(-1, src.read())
        //
        src = ByteArrayInputStream(byteArrayOf(0x17, 0x18, 0x13, 0x25, 0x02))
        Assertions.assertEquals(expected, src.readInt())
        Assertions.assertEquals(0x02, src.read())
    }

    @Test
    fun readIntEOFExceptionTest() {
        repeat(4) { i ->
            val src = MockInputStream { j ->
                if (i == j) -1 else j
            }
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
            val src = MockInputStream { j ->
                if (i == j) throw expected else j
            }
            val actual = Assertions.assertThrows(IOException::class.java) {
                src.readInt()
            }
            Assertions.assertSame(expected, actual)
            Assertions.assertEquals(i, src.index)
        }
    }
}
