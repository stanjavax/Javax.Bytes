package org.stanjavax.bytes

import java.io.OutputStream
import java.io.InputStream

fun OutputStream.writeInt(value: Int) {
    write(value.shr(24))
    write(value.shr(16))
    write(value.shr(8))
    write(value)
}
