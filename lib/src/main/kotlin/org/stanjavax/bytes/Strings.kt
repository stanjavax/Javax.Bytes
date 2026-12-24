package org.stanjavax.bytes

import java.util.Locale

/**
 * Usage:
 * ```
 * val number: Byte = 0x42
 * val expected = "42"
 * assertEquals(expected, number.hex())
 * ```
 *
 * @author [Stanley Wintergreen](https://github.com/kepocnhh)
 * @since 0.3.0
 */
fun Byte.hex(locale: Locale = Locale.US): String {
    return String.format(locale, "%02x", toInt().and(0xff))
}
