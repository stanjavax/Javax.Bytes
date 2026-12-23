package org.stanjavax.bytes

import java.util.Locale

fun Byte.hex(locale: Locale = Locale.US): String {
    return String.format(locale, "%02x", toInt().and(0xff))
}
