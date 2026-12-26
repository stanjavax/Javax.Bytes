package org.stanjavax.bytes

import java.io.InputStream

internal class MockInputStream(
    private val onRead: (index: Int) -> Int,
) : InputStream() {
    var index: Int = -1
        private set

    override fun read(): Int {
        return onRead(++index)
    }
}
