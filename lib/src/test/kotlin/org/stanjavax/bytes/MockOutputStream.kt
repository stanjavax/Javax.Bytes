package org.stanjavax.bytes

import java.io.OutputStream
import java.util.concurrent.atomic.AtomicInteger

internal class MockOutputStream(
    private val onWrite: (index: Int, value: Int) -> Unit,
) : OutputStream() {
    private val indices = AtomicInteger(-1)

    override fun write(b: Int) {
        onWrite(indices.incrementAndGet(), b)
    }
}
