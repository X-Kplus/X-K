package com.xk.passwordstrength.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnalyzerTest {

    private val analyzer = PasswordAnalyzer()

    @Test
    fun `empty password returns empty analysis`() {
        val a = analyzer.analyze("")
        assertEquals(0, a.length)
        assertEquals(0, a.score)
        assertEquals(SecurityTier.VERY_WEAK, a.tier)
    }

    @Test
    fun `very weak password gets low score`() {
        val a = analyzer.analyze("1")
        assertTrue("Short password score should be low", a.score < 20)
        assertEquals(SecurityTier.VERY_WEAK, a.tier)
    }

    @Test
    fun `common password gets low score`() {
        val a = analyzer.analyze("password")
        assertTrue("Dictionary password should be weak", a.score < 40)
    }

    @Test
    fun `strong generated password gets high score`() {
        val a = analyzer.analyze("Zx9!qP7\$mK2#vL4^nT1")
        assertTrue("Strong password should be high score, got ${a.score}", a.score >= 60)
    }

    @Test
    fun `pattern detection flags repeats`() {
        val a = analyzer.analyze("aaaabbbbcccc")
        assertTrue(a.hasRepeats)
    }

    @Test
    fun `pattern detection flags sequences`() {
        val a = analyzer.analyze("abcdefgh")
        assertTrue(a.hasSequences)
    }

    @Test
    fun `pattern detection flags keyboard patterns`() {
        val a = analyzer.analyze("qwerty123")
        assertTrue(a.hasKeyboardPatterns)
    }

    @Test
    fun `entropy is non-negative`() {
        val a = analyzer.analyze("Some1!Pass")
        assertTrue(a.entropyBits >= 0)
    }

    @Test
    fun `crack time estimates are present`() {
        val a = analyzer.analyze("Some1!Pass")
        // Crack times should be non-null (label resource set).
        assertTrue(a.crackTimeOnline.labelRes != 0)
        assertTrue(a.crackTimeOffline.labelRes != 0)
        assertTrue(a.crackTimeGpu.labelRes != 0)
    }

    @Test
    fun `recommendations present for empty password`() {
        val a = analyzer.analyze("")
        assertTrue(a.recommendations.isNotEmpty())
    }
}
