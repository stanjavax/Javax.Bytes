package org.stanjavax.bytes

import java.io.InputStream

internal class MockInputStream(
    private val onRead: (index: Int) -> Int = { error("No mocks!") },
    private val onReadBytes: (index: Int, ByteArray, off: Int, len: Int) -> Int = { _, _, _, _ -> error("No mocks!") },
) : InputStream() {
    var index: Int = -1
        private set

    override fun read(): Int {
        return onRead(++index)
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        return onReadBytes(++index, b, off, len)
    }
}
