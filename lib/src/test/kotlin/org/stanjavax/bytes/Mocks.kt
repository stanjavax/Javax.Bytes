package org.stanjavax.bytes

internal object Mocks {
    fun bytes(vararg values: Int): ByteArray {
        return ByteArray(values.size) {
            val value = values[it]
            require(value in 0x00..0xff)
            value.toByte()
        }
    }
}
