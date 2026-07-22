package com.xk.passwordstrength.domain

/**
 * Detects structural weaknesses in a password:
 *  - Repeated characters (e.g. "aaa", "111")
 *  - Sequential characters (alphabetical "abc", numerical "123", reverse "zyx")
 *  - QWERTY / spatial keyboard patterns (horizontal, vertical, diagonal runs)
 */
object PatternMatcher {

    private val ALPHABET = "abcdefghijklmnopqrstuvwxyz"
    private val DIGITS = "0123456789"

    // QWERTY keyboard rows.
    private val QWERTY_ROWS = listOf(
        "qwertyuiop",
        "asdfghjkl",
        "zxcvbnm"
    )

    // Common diagonal-ish keyboard adjacency runs.
    private val QWERTY_PATTERNS = buildList {
        // Horizontal rows
        addAll(QWERTY_ROWS)
        addAll(QWERTY_ROWS.map { it.reversed() })
        // Shifted rows (numeric row)
        addAll(listOf("1234567890", "0987654321"))
        // Common diagonal runs on the main keyboard block
        addAll(listOf("qaz", "wsx", "edc", "rfv", "tgb", "yhn", "ujm", "ik", "ol", "p"))
        addAll(listOf("zaq", "xsw", "cde", "vfr", "bgt", "nhy", "mju"))
    }

    /**
     * Returns true if the password contains a run of [minRun] or more repeated characters.
     */
    fun hasRepeatedCharacters(password: String, minRun: Int = 3): Boolean {
        if (password.length < minRun) return false
        var run = 1
        for (i in 1 until password.length) {
            if (password[i] == password[i - 1]) {
                run++
                if (run >= minRun) return true
            } else {
                run = 1
            }
        }
        return false
    }

    /**
     * Returns true if the password contains an alphabetical or numerical sequence
     * (forward or reverse) of [minRun] or more characters.
     */
    fun hasSequentialCharacters(password: String, minRun: Int = 3): Boolean {
        if (password.length < minRun) return false
        val lower = password.lowercase()
        return containsSequence(lower, ALPHABET, minRun) ||
            containsSequence(lower, ALPHABET.reversed(), minRun) ||
            containsSequence(lower, DIGITS, minRun) ||
            containsSequence(lower, DIGITS.reversed(), minRun)
    }

    private fun containsSequence(text: String, source: String, minRun: Int): Boolean {
        for (i in 0..source.length - minRun) {
            val sub = source.substring(i, i + minRun)
            if (text.contains(sub)) return true
        }
        return false
    }

    /**
     * Returns true if the (lowercased) password contains any known QWERTY keyboard pattern
     * of [minRun] or more characters.
     */
    fun hasKeyboardPattern(password: String, minRun: Int = 4): Boolean {
        if (password.length < minRun) return false
        val lower = password.lowercase()
        for (pattern in QWERTY_PATTERNS) {
            for (i in 0..pattern.length - minRun) {
                val sub = pattern.substring(i, i + minRun)
                if (lower.contains(sub)) return true
            }
        }
        return false
    }
}
