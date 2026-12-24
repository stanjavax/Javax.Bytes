package org.stanjavax.bytes

import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream

fun OutputStream.writeInt(value: Int) {
    write(value.shr(24))
    write(value.shr(16))
    write(value.shr(8))
    write(value)
}

fun InputStream.readInt(): Int {
    var result = 0
    for (i in 0..3) {
        val read = read()
        if (read < 0) throw EOFException()
        result = result.or(read.and(0xff).shl(24 - i * 8))
    }
    return result
}
