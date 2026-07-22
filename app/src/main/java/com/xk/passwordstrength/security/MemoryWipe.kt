package com.xk.passwordstrength.security

import java.util.Arrays

/**
 * Zero-trust memory-wiping utilities for sensitive character buffers.
 */
object MemoryWipe {
    fun wipe(arr: CharArray) {
        Arrays.fill(arr, '\u0000')
    }

    fun wipe(arr: ByteArray) {
        Arrays.fill(arr, 0)
    }
}
