package org.stanjavax.bytes

/**
 * Usage:
 * ```
 * val number: Byte = 0x42
 * val expected = "42"
 * assertEquals(expected, number.hex())
 * ```
 *v
 * @author [Stanley Wintergreen](https://github.com/kepocnhh)
 * @since 0.3.0
 */
fun Byte.hex(): String {
    return String.format("%02x", toInt().and(0xff))
}

fun ByteArray.hex(): String {
    if (isEmpty()) return ""
    val builder = StringBuilder()
    builder.append(get(0).hex())
    for (i in 1 until size) {
        builder.append(get(i).hex())
    }
    return builder.toString()
}
