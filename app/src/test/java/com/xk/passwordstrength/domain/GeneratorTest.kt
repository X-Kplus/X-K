package com.xk.passwordstrength.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeneratorTest {

    @Test
    fun `generated password has the requested length`() {
        for (len in listOf(4, 8, 16, 32, 64)) {
            val pw = PasswordGenerator.generate(GeneratorConfig(length = len))
            assertEquals(len, pw.length)
        }
    }

    @Test
    fun `generated password uses only the selected charsets`() {
        val config = GeneratorConfig(
            length = 32,
            includeUppercase = true,
            includeLowercase = false,
            includeNumbers = false,
            includeSymbols = false
        )
        val pw = PasswordGenerator.generate(config)
        for (c in pw) {
            assertTrue("Char $c should be uppercase", c in 'A'..'Z')
        }
    }

    @Test
    fun `exclude similar removes ambiguous characters`() {
        val config = GeneratorConfig(
            length = 32,
            includeUppercase = false,
            includeLowercase = true,
            includeNumbers = true,
            includeSymbols = false,
            excludeSimilar = true
        )
        for (i in 0 until 20) {
            val pw = PasswordGenerator.generate(config)
            assertFalse('0' in pw)
            assertFalse('l' in pw)
            assertFalse('O' in pw)
            assertFalse('1' in pw)
            assertFalse('I' in pw)
            assertFalse('o' in pw)
        }
    }

    @Test
    fun `batch generation produces the requested count`() {
        val results = PasswordGenerator.generateBatch(GeneratorConfig(length = 16), 10)
        assertEquals(10, results.size)
    }

    @Test
    fun `batch generation is bounded between 1 and 50`() {
        assertEquals(1, PasswordGenerator.generateBatch(GeneratorConfig(), 0).size)
        assertEquals(50, PasswordGenerator.generateBatch(GeneratorConfig(), 100).size)
    }

    @Test
    fun `two generated passwords differ in general`() {
        val a = PasswordGenerator.generate(GeneratorConfig(length = 32))
        val b = PasswordGenerator.generate(GeneratorConfig(length = 32))
        // Highly likely to be different; allow rare collision only if truly equal.
        assertTrue("Generated passwords should differ", a != b)
    }

    @Test
    fun `charset pool has expected characters`() {
        val pool = PasswordGenerator.buildPool(GeneratorConfig(includeUppercase = true, includeLowercase = false, includeNumbers = false, includeSymbols = false))
        assertTrue(pool.isNotEmpty())
        // Should contain at least one uppercase letter.
        var hasUpper = false
        for (c in pool) if (c in 'A'..'Z') hasUpper = true
        assertTrue(hasUpper)
    }
}
