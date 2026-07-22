package com.xk.passwordstrength.domain

import java.security.SecureRandom

/**
 * Configuration for the password generator.
 */
data class GeneratorConfig(
    val length: Int = 16,
    val includeUppercase: Boolean = true,
    val includeLowercase: Boolean = true,
    val includeNumbers: Boolean = true,
    val includeSymbols: Boolean = true,
    val excludeSimilar: Boolean = false,
    val excludeAmbiguous: Boolean = false
) {
    init {
        require(length in 4..128) { "Length must be between 4 and 128" }
    }
}

object PasswordGenerator {

    private val UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray()
    private val LOWER = "abcdefghijklmnopqrstuvwxyz".toCharArray()
    private val DIGITS = "0123456789".toCharArray()
    private val SYMBOLS = "!@#\$%^&*()-_=+[]{}|;:,.<>?/~`".toCharArray()

    private val SIMILAR_CHARS = setOf('l', '1', 'I', 'O', '0', 'o')
    private val AMBIGUOUS_CHARS = setOf('{', '}', '[', ']', '(', ')', '/', '\\', '\'', '"', '`', ',')

    private val random: SecureRandom = SecureRandom()

    /**
     * Generate a single password according to [config].
     */
    fun generate(config: GeneratorConfig): String {
        val pool = buildPool(config)
        require(pool.isNotEmpty()) { "No characters available with current configuration" }
        val length = config.length.coerceIn(4, 128)
        val sb = StringBuilder(length)
        for (i in 0 until length) {
            val idx = random.nextInt(pool.size)
            sb.append(pool[idx])
        }
        return sb.toString()
    }

    /**
     * Generate a batch of [count] unique passwords (1..50) using the given [config].
     */
    fun generateBatch(config: GeneratorConfig, count: Int): List<String> {
        val n = count.coerceIn(1, 50)
        val result = ArrayList<String>(n)
        var attempts = 0
        while (result.size < n && attempts < n * 10) {
            val pw = generate(config)
            if (pw !in result) result.add(pw)
            attempts++
        }
        // Fill remaining duplicates if uniqueness could not be satisfied.
        while (result.size < n) result.add(generate(config))
        return result
    }

    fun buildPool(config: GeneratorConfig): CharArray {
        if (!config.includeUppercase && !config.includeLowercase &&
            !config.includeNumbers && !config.includeSymbols
        ) {
            return CharArray(0)
        }

        val builder = ArrayList<Char>(128)
        if (config.includeUppercase) builder.addAll(UPPER.toList())
        if (config.includeLowercase) builder.addAll(LOWER.toList())
        if (config.includeNumbers) builder.addAll(DIGITS.toList())
        if (config.includeSymbols) builder.addAll(SYMBOLS.toList())

        var pool = builder.toCharArray()

        if (config.excludeSimilar) {
            pool = pool.filter { it !in SIMILAR_CHARS }.toCharArray()
        }
        if (config.excludeAmbiguous) {
            pool = pool.filter { it !in AMBIGUOUS_CHARS }.toCharArray()
        }

        // Ensure at least one character from every selected set is present.
        val ensured = ensureOneOfEach(pool, config)
        return ensured
    }

    private fun ensureOneOfEach(pool: CharArray, config: GeneratorConfig): CharArray {
        val result = ArrayList<Char>(pool.toList())
        if (config.includeUppercase && result.none { it.isUpperCase() && it !in SIMILAR_CHARS }) {
            UPPER.firstOrNull { it !in SIMILAR_CHARS && it !in AMBIGUOUS_CHARS }?.let { result.add(it) }
        }
        if (config.includeLowercase && result.none { it.isLowerCase() && it !in SIMILAR_CHARS }) {
            LOWER.firstOrNull { it !in SIMILAR_CHARS && it !in AMBIGUOUS_CHARS }?.let { result.add(it) }
        }
        if (config.includeNumbers && result.none { it.isDigit() && it !in SIMILAR_CHARS }) {
            DIGITS.firstOrNull { it !in SIMILAR_CHARS && it !in AMBIGUOUS_CHARS }?.let { result.add(it) }
        }
        if (config.includeSymbols && result.none { !it.isLetterOrDigit() && it !in AMBIGUOUS_CHARS }) {
            SYMBOLS.firstOrNull { it !in AMBIGUOUS_CHARS && it !in SIMILAR_CHARS }?.let { result.add(it) }
        }
        return result.toCharArray()
    }
}
