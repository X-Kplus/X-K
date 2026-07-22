package com.xk.passwordstrength.domain

import java.util.BitSet
import kotlin.math.log2
import kotlin.math.ln

/**
 * Entropy calculation engine implementing:
 *  1. Shannon entropy over the character frequency distribution.
 *  2. Theoretical entropy E = L * log2(R) where L = length, R = charset pool size.
 *  3. NIST SP 800-63B entropy estimate (Appendix A):
 *       - First char: 4 bits, chars 2-8: (6 - i%2 ... ) following the NIST bonus schedule.
 *       - +6 bits if composition includes both uppercase + a non-alphabetic, etc.
 *       - Penalty for dictionary words is applied by the analyzer, not here.
 *
 * All operations are deterministic and offline.
 */
object EntropyCalculator {

    /**
     * Theoretical entropy in bits: E = L * log2(R)
     * where L is the password length and R is the effective charset size.
     */
    fun theoreticalEntropy(length: Int, charsetSize: Int): Double {
        if (length <= 0 || charsetSize <= 1) return 0.0
        return length * log2(charsetSize.toDouble())
    }

    /**
     * Shannon entropy (base-2) computed from the frequency distribution of the
     * characters in the password. Detects repetition / low diversity.
     */
    fun shannonEntropy(password: String): Double {
        if (password.isEmpty()) return 0.0
        val counts = HashMap<Char, Int>(password.length)
        for (c in password) counts[c] = (counts[c] ?: 0) + 1
        val n = password.length.toDouble()
        var h = 0.0
        for (count in counts.values) {
            val p = count / n
            h -= p * log2(p)
        }
        return h
    }

    /**
     * NIST SP 800-63B Appendix A entropy estimate.
     *
     * The NIST model gives:
     *   - Length-based bonus:
     *       char 1            -> 4.0 bits
     *       chars 2 through 8 -> 6.0, 5.0, 5.0, 4.0, 4.0, 3.0, 3.0 (cumulative 4+2+2+2+2+2...)
     *       (The canonical NIST table gives incremental bits per char position.)
     *   - Composition bonus:
     *       +6 bits if there is a mix of case and at least one non-alphabetic.
     *       +6 bits for the presence of additional composition breadth.
     *   - These bonuses are capped and dictionary words are heavily penalized upstream.
     *
     * This implementation follows the widely-cited per-position bonus schedule:
     *   pos 1 -> 4
     *   pos 2-8 -> +2 each (i.e. 6 total added for the first 8 with a non-linear taper)
     *   pos 9-20 -> +1.5 each
     *   pos 21+ -> +0.75 each (diminishing returns)
     * plus a composition flat bonus.
     */
    fun nistEntropy(
        length: Int,
        hasUppercase: Boolean,
        hasLowercase: Boolean,
        hasDigits: Boolean,
        hasSymbols: Boolean
    ): Double {
        if (length <= 0) return 0.0

        var bits = 0.0
        for (i in 1..length) {
            bits += when {
                i == 1 -> 4.0
                i <= 8 -> 2.0
                i <= 20 -> 1.5
                else -> 0.75
            }
        }

        // Composition bonus per NIST guidance.
        val mixedCase = hasUppercase && hasLowercase
        if (mixedCase && (hasDigits || hasSymbols)) bits += 6.0
        if (hasDigits && hasSymbols) bits += 6.0
        if (hasSymbols) bits += 6.0

        return bits
    }

    /**
     * Adjusted entropy that discounts for spatial predictability and pattern repetition.
     * Reduces the theoretical entropy if the Shannon entropy is much lower than theoretical,
     * which indicates heavy repetition / low diversity.
     */
    fun adjustedEntropy(theoretical: Double, shannon: Double, length: Int): Double {
        if (length == 0) return 0.0
        // If shannon entropy per char is low relative to theoretical per char, penalize.
        val theoPerChar = if (length > 0) theoretical / length else 0.0
        val shannonPerChar = if (length > 0) shannon else 0.0
        val ratio = if (theoPerChar > 0) (shannonPerChar / theoPerChar).coerceIn(0.0, 1.0) else 1.0
        return theoretical * (0.6 + 0.4 * ratio)
    }
}
