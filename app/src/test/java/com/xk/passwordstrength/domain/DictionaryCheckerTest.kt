package com.xk.passwordstrength.domain

import org.junit.Assert.assertTrue
import org.junit.Test

class DictionaryCheckerTest {

    @Test
    fun `detects common dictionary word`() {
        assertTrue(DictionaryChecker.isCommonPassword("password"))
        assertTrue(DictionaryChecker.isCommonPassword("qwerty"))
        assertTrue(DictionaryChecker.isCommonPassword("letmein"))
        assertTrue(DictionaryChecker.isCommonPassword("123456"))
    }

    @Test
    fun `detects common word embedded in larger password`() {
        assertTrue(DictionaryChecker.isCommonPassword("password12345"))
        assertTrue(DictionaryChecker.isCommonPassword("myqwerty1"))
    }

    @Test
    fun `detects leet-speak variant`() {
        assertTrue(DictionaryChecker.isCommonPassword("p@ssword"))
        assertTrue(DictionaryChecker.isCommonPassword("p@ssw0rd"))
    }
}
