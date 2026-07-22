package com.xk.passwordstrength.domain

import java.util.Arrays

/**
 * The top-level password analyzer that orchestrates entropy calculation, pattern
 * detection, dictionary checking, crack-time estimation, scoring and recommendations.
 *
 * All operations are deterministic, synchronous and offline.
 */
class PasswordAnalyzer {

    fun analyze(input: String): PasswordAnalysis {
        if (input.isEmpty()) return PasswordAnalysis.EMPTY

        // Work with a char array to enable memory wiping at the end.
        val chars = input.toCharArray()
        try {
            val length = chars.size
            var hasUpper = false
            var hasLower = false
            var hasDigits = false
            var hasSymbols = false
            var hasUnicodeSymbols = false

            // Track the size of the effective character pool.
            var usesUpper = false
            var usesLower = false
            var usesDigits = false
            var usesAsciiSymbols = false

            for (c in chars) {
                when {
                    c in 'A'..'Z' -> { hasUpper = true; usesUpper = true }
                    c in 'a'..'z' -> { hasLower = true; usesLower = true }
                    c in '0'..'9' -> { hasDigits = true; usesDigits = true }
                    c <= '\u007F' -> { hasSymbols = true; usesAsciiSymbols = true }
                    else -> { hasUnicodeSymbols = true; hasSymbols = true }
                }
            }

            // Charset pool size for theoretical entropy.
            var charsetSize = 0
            if (usesUpper) charsetSize += 26
            if (usesLower) charsetSize += 26
            if (usesDigits) charsetSize += 10
            if (usesAsciiSymbols) charsetSize += 33
            if (hasUnicodeSymbols) charsetSize += 128 // conservative extra pool for unicode symbols
            if (charsetSize == 0) charsetSize = 1

            val shannon = EntropyCalculator.shannonEntropy(input)
            val theoretical = EntropyCalculator.theoreticalEntropy(length, charsetSize)
            val nist = EntropyCalculator.nistEntropy(length, hasUpper, hasLower, hasDigits, hasSymbols)
            val entropyBits = EntropyCalculator.adjustedEntropy(theoretical, shannon, length)

            val hasRepeats = PatternMatcher.hasRepeatedCharacters(input)
            val hasSequences = PatternMatcher.hasSequentialCharacters(input)
            val hasKeyboard = PatternMatcher.hasKeyboardPattern(input)
            val isDictionary = DictionaryChecker.isCommonPassword(input)

            // Score calculation: weighted blend of entropy + penalties + bonuses.
            var score = computeScore(
                entropyBits = entropyBits,
                length = length,
                hasRepeats = hasRepeats,
                hasSequences = hasSequences,
                hasKeyboard = hasKeyboard,
                isDictionary = isDictionary,
                hasUpper = hasUpper,
                hasLower = hasLower,
                hasDigits = hasDigits,
                hasSymbols = hasSymbols
            ).coerceIn(0, 100)

            val tier = SecurityTier.fromScore(score)

            val crackOnline = CrackTimeEstimator.estimateOnline(entropyBits)
            val crackOffline = CrackTimeEstimator.estimateOffline(entropyBits)
            val crackGpu = CrackTimeEstimator.estimateGpu(entropyBits)

            val recommendations = RecommendationsEngine.recommend(
                PasswordAnalysis(
                    password = input,
                    length = length,
                    hasUppercase = hasUpper,
                    hasLowercase = hasLower,
                    hasDigits = hasDigits,
                    hasSymbols = hasSymbols,
                    hasUnicodeSymbols = hasUnicodeSymbols,
                    charsetSize = charsetSize,
                    shannonEntropy = shannon,
                    nistEntropy = nist,
                    entropyBits = entropyBits,
                    score = score,
                    tier = tier,
                    hasRepeats = hasRepeats,
                    hasSequences = hasSequences,
                    hasKeyboardPatterns = hasKeyboard,
                    isDictionaryWord = isDictionary,
                    crackTimeOnline = crackOnline,
                    crackTimeOffline = crackOffline,
                    crackTimeGpu = crackGpu,
                    recommendations = emptyList()
                )
            )

            return PasswordAnalysis(
                password = input,
                length = length,
                hasUppercase = hasUpper,
                hasLowercase = hasLower,
                hasDigits = hasDigits,
                hasSymbols = hasSymbols,
                hasUnicodeSymbols = hasUnicodeSymbols,
                charsetSize = charsetSize,
                shannonEntropy = shannon,
                nistEntropy = nist,
                entropyBits = entropyBits,
                score = score,
                tier = tier,
                hasRepeats = hasRepeats,
                hasSequences = hasSequences,
                hasKeyboardPatterns = hasKeyboard,
                isDictionaryWord = isDictionary,
                crackTimeOnline = crackOnline,
                crackTimeOffline = crackOffline,
                crackTimeGpu = crackGpu,
                recommendations = recommendations
            )
        } finally {
            // Zero-trust: wipe the working char buffer.
            Arrays.fill(chars, '\u0000')
        }
    }

    /**
     * Score blend:
     *  - Entropy contributes up to 60 points (capped at 80 bits for full score).
     *  - Length contributes up to 20 points.
     *  - Composition breadth contributes up to 20 points (4 classes * 5).
     *  - Penalties for patterns / dictionary words.
     */
    private fun computeScore(
        entropyBits: Double,
        length: Int,
        hasRepeats: Boolean,
        hasSequences: Boolean,
        hasKeyboard: Boolean,
        isDictionary: Boolean,
        hasUpper: Boolean,
        hasLower: Boolean,
        hasDigits: Boolean,
        hasSymbols: Boolean
    ): Int {
        // Entropy component (max 60).
        val entropyScore = (entropyBits / 80.0 * 60.0).coerceIn(0.0, 60.0)

        // Length component (max 20).
        val lengthScore = when {
            length >= 16 -> 20.0
            length >= 12 -> 15.0
            length >= 8 -> 10.0
            length >= 6 -> 6.0
            else -> 2.0
        }

        // Composition breadth (max 20): 5 per class present.
        var composition = 0
        if (hasUpper) composition += 5
        if (hasLower) composition += 5
        if (hasDigits) composition += 5
        if (hasSymbols) composition += 5

        var total = entropyScore + lengthScore + composition

        // Penalties.
        if (isDictionary) total *= 0.3
        if (hasKeyboard) total *= 0.6
        if (hasSequences) total *= 0.8
        if (hasRepeats) total *= 0.85
        if (length < 8) total *= 0.5

        return total.toInt()
    }
}
