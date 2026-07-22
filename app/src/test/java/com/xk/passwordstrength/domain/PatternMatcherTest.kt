package com.xk.passwordstrength.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternMatcherTest {

    @Test
    fun `detects repeated characters`() {
        assertTrue(PatternMatcher.hasRepeatedCharacters("aaa"))
        assertTrue(PatternMatcher.hasRepeatedCharacters("hello"))
        assertFalse(PatternMatcher.hasRepeatedCharacters("abcdef"))
    }

    @Test
    fun `detects alphabetical sequences`() {
        assertTrue(PatternMatcher.hasSequentialCharacters("abc"))
        assertTrue(PatternMatcher.hasSequentialCharacters("xyzabc"))
        assertFalse(PatternMatcher.hasSequentialCharacters("axe"))
    }

    @Test
    fun `detects numerical sequences`() {
        assertTrue(PatternMatcher.hasSequentialCharacters("1234"))
        assertTrue(PatternMatcher.hasSequentialCharacters("9876"))
        assertFalse(PatternMatcher.hasSequentialCharacters("13579"))
    }

    @Test
    fun `detects reverse sequences`() {
        assertTrue(PatternMatcher.hasSequentialCharacters("cba"))
        assertTrue(PatternMatcher.hasSequentialCharacters("321"))
    }

    @Test
    fun `detects QWERTY keyboard patterns`() {
        assertTrue(PatternMatcher.hasKeyboardPattern("qwerty"))
        assertTrue(PatternMatcher.hasKeyboardPattern("asdfgh"))
        assertTrue(PatternMatcher.hasKeyboardPattern("123456"))
        assertFalse(PatternMatcher.hasKeyboardPattern("abc"))
    }
}
