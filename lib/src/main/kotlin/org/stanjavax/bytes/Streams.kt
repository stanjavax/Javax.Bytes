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
 * @author [Stanley Wintergreen](https://github.com/kepocnhh)
 * @since 0.3.0
 */
@Suppress("MagicNumber")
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

/**
 * Writes exactly eight bytes representing [value] in big-endian order.
 *
 * Usage:
 * ```
 * val value: Long = 0x01763842eceb5ada
 * val stream = ByteArrayOutputStream()
 * stream.writeLong(value = value)
 * val expected = "01763842eceb5ada".hexToByteArray()
 * assertTrue(expected.contentEquals(stream.toByteArray()))
 * ```
 *
 * @author [Stanley Wintergreen](https://github.com/kepocnhh)
 * @since 0.3.3
 */
@Suppress("MagicNumber")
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

/**
 * Reads exactly eight bytes representing a [Long] in big-endian order.
 *
 * Usage:
 * ```
 * val bytes = "02ba109d24241fe2".hexToByteArray()
 * val stream = ByteArrayInputStream(bytes)
 * val expected: Long = 0x02ba109d24241fe2
 * assertEquals(expected, stream.readLong())
 * ```
 *
 * @throws EOFException if the end of the stream is reached before eight bytes are read
 * @author [Stanley Wintergreen](https://github.com/kepocnhh)
 * @since 0.3.3
 */
fun InputStream.readLong(): Long {
    var result = 0L
    repeat(8) {
        val read = read()
        if (read < 0) throw EOFException()
        result = result.shl(8).or(read.toLong())
    }
    return result
}

/**
 * Reads exactly `dst.size` bytes from [this] stream into [dst].
 *
 * Does not read from [this] stream if `dst.size == 0`.
 *
 * The state of [this] and [dst] is unspecified if reading fails.
 *
 * Usage:
 * ```
 * val expected = "9e6479fb2ad7749e".hexToByteArray()
 * val stream = ByteArrayInputStream(expected)
 * val actual = ByteArray(8)
 * stream.readOrThrow(actual)
 * assertTrue(expected.contentEquals(actual))
 * ```
 *
 * @throws EOFException if the end of [this] stream is reached before `dst.size` bytes are read
 * @author [Stanley Wintergreen](https://github.com/kepocnhh)
 * @since 0.3.4
 */
fun InputStream.readOrThrow(dst: ByteArray) {
    var remaining = dst.size
    while (remaining > 0) {
        val read = read(dst, dst.size - remaining, remaining)
        if (read < 0) throw EOFException()
        remaining -= read
    }
}

/**
 * Skips exactly [size] bytes from [this] stream.
 *
 * Does not read or skip any byte if `size == 0`.
 *
 * The state of [this] is unspecified if skipping fails.
 *
 * Usage:
 * ```
 * val stream = ByteArrayInputStream("009eb7469f16735e".hexToByteArray())
 * stream.skipOrThrow(4)
 * assertTrue("9f16735e".hexToByteArray().contentEquals(stream.readBytes()))
 * ```
 *
 * @throws EOFException if the end of [this] stream is reached before [size] bytes are skipped
 * @throws IllegalArgumentException if [size] is negative
 * @author [Stanley Wintergreen](https://github.com/kepocnhh)
 * @since 0.3.4
 */
fun InputStream.skipOrThrow(size: Int) {
    require(size >= 0)
    var remaining = size.toLong()
    while (remaining > 1) {
        remaining -= skip(remaining - 1)
        if (read() < 0) throw EOFException()
        remaining -= 1
    }
    if (remaining == 1L && read() < 0) throw EOFException()
}
