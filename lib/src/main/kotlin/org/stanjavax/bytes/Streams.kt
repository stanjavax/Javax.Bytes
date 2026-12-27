package org.stanjavax.bytes

import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream

/**
 * Writes exactly four bytes representing [value] in big-endian order.
 *
 * Usage:
 * ```
 * val value: Int = 0x17181325
 * val stream = ByteArrayOutputStream()
 * stream.writeInt(value = value)
 * val expected = byteArrayOf(0x17, 0x18, 0x13, 0x25)
 * assertTrue(expected.contentEquals(stream.toByteArray()))
 * ```
 *
 * @throws java.io.IOException if an I/O error occurs while writing any byte
 * @author [Stanley Wintergreen](https://github.com/kepocnhh)
 * @since 0.3.0
 */
fun OutputStream.writeInt(value: Int) {
    write(value.shr(24))
    write(value.shr(16))
    write(value.shr(8))
    write(value)
}

/**
 * Reads exactly four bytes representing an [Int] in big-endian order.
 *
 * Usage:
 * ```
 * val bytes = byteArrayOf(0x17, 0x18, 0x13, 0x25)
 * val stream = ByteArrayInputStream(bytes)
 * val expected: Int = 0x17181325
 * assertEquals(expected, stream.readInt())
 * ```
 *
 * @throws EOFException if the end of the stream is reached before four bytes are read
 * @throws java.io.IOException if an I/O error occurs while reading any byte
 * @author [Stanley Wintergreen](https://github.com/kepocnhh)
 * @since 0.3.0
 */
fun InputStream.readInt(): Int {
    var result = 0
    repeat(4) {
        val read = read()
        if (read < 0) throw EOFException()
        result = result.shl(8).or(read)
    }
    return result
}

fun OutputStream.writeLong(value: Long) {
    write(value.shr(56).toInt())
    write(value.shr(48).toInt())
    write(value.shr(40).toInt())
    write(value.shr(32).toInt())
    write(value.shr(24).toInt())
    write(value.shr(16).toInt())
    write(value.shr(8).toInt())
    write(value.toInt())
}

fun InputStream.readLong(): Long {
    var result = 0L
    repeat(8) {
        val read = read()
        if (read < 0) throw EOFException()
        result = result.shl(8).or(read.toLong())
    }
    return result
}
