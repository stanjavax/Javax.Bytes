package org.stanjavax.bytes

private val HexDigits = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f')

/**
 * Usage:
 * ```
 * val number: Byte = 0x42
 * val expected = "42"
 * assertEquals(expected, number.hex())
 * ```
 *
 * ```
 * val number: Byte = 0x0A
 * val expected = "0a"
 * assertEquals(expected, number.hex())
 * ```
 *
 * ```
 * val number: Byte = -1
 * val expected = "ff"
 * assertEquals(expected, number.hex())
 * ```
 *
 * @receiver treated as an unsigned value
 * @return exactly `two` lowercase hexadecimal digits with a leading zero if necessary
 * @author [Stanley Wintergreen](https://github.com/kepocnhh)
 * @since 0.3.0
 */
fun Byte.hex(): String {
    val value = toInt().and(0xff)
    return String(charArrayOf(HexDigits[value.shr(0x04)], HexDigits[value.and(0x0f)]))
}

/**
 * Usage:
 * ```
 * val bytes = byteArrayOf(0x42, 0x0A, -1)
 * val expected = "420aff"
 * assertEquals(expected, bytes.hex())
 * ```
 *
 * @receiver each [Byte] is treated as an unsigned value
 * @return exactly `two` lowercase hexadecimal digits per [Byte], with leading zeros if necessary, no separators
 * @throws IllegalArgumentException if there are more than `Int.MAX_VALUE / 2` bytes
 * @author [Stanley Wintergreen](https://github.com/kepocnhh)
 * @since 0.3.1
 */
fun ByteArray.hex(): String {
    require(size <= Int.MAX_VALUE / 2)
    val dst = CharArray(size * 2)
    for (i in indices) {
        val value = get(i).toInt().and(0xff)
        dst[i * 2] = HexDigits[value.shr(0x04)]
        dst[i * 2 + 1] = HexDigits[value.and(0x0f)]
    }
    return String(dst)
}
