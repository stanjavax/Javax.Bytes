package org.stanjavax.bytes

import java.io.OutputStream

internal class MockOutputStream(
    private val onWrite: (index: Int, value: Int) -> Unit,
) : OutputStream() {
    var index: Int = -1
        private set

    override fun write(b: Int) {
        onWrite(++index, b)
    }
}
