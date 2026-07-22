package com.xk.passwordstrength.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EntropyCalculatorTest {

    @Test
    fun `theoretical entropy for empty password is zero`() {
        assertEquals(0.0, EntropyCalculator.theoreticalEntropy(0, 26), 0.001)
    }

    @Test
    fun `theoretical entropy scales with length and charset`() {
        val e8 = EntropyCalculator.theoreticalEntropy(8, 26)
        val e16 = EntropyCalculator.theoreticalEntropy(16, 26)
        assertTrue("Doubling length should roughly double entropy", e16 > e8 * 1.9)
        val e8Big = EntropyCalculator.theoreticalEntropy(8, 94)
        assertTrue("Larger charset should give more entropy", e8Big > e8)
    }

    @Test
    fun `shannon entropy for uniform password is log2 of distinct chars`() {
        // "abcd" has 4 distinct symbols, uniform -> entropy = log2(4) = 2 bits per char = 2.0
        val h = EntropyCalculator.shannonEntropy("abcd")
        assertEquals(2.0, h, 0.001)
    }

    @Test
    fun `shannon entropy for repeated chars is lower`() {
        val hRepeated = EntropyCalculator.shannonEntropy("aaaa")
        val hDistinct = EntropyCalculator.shannonEntropy("abcd")
        assertTrue("Repeated chars have lower entropy", hRepeated < hDistinct)
        assertEquals(0.0, hRepeated, 0.001)
    }

    @Test
    fun `nist entropy is positive for any non-empty password`() {
        val e = EntropyCalculator.nistEntropy(8, true, true, true, false)
        assertTrue("NIST entropy should be positive", e > 0)
    }

    @Test
    fun `nist entropy grows with length`() {
        val short = EntropyCalculator.nistEntropy(4, true, true, true, true)
        val long = EntropyCalculator.nistEntropy(24, true, true, true, true)
        assertTrue(long > short)
    }

    @Test
    fun `adjusted entropy is non-negative`() {
        val a = EntropyCalculator.adjustedEntropy(50.0, 3.0, 12)
        assertTrue(a >= 0)
        assertTrue(a <= 50.0)
    }
}
