package com.xk.passwordstrength.domain

/**
 * Complete result of analyzing a single password.
 * All fields are computed offline in real time.
 */
data class PasswordAnalysis(
    val password: String,
    val length: Int,
    val hasUppercase: Boolean,
    val hasLowercase: Boolean,
    val hasDigits: Boolean,
    val hasSymbols: Boolean,
    val hasUnicodeSymbols: Boolean,
    val charsetSize: Int,
    val shannonEntropy: Double,
    val nistEntropy: Double,
    val entropyBits: Double,
    val score: Int,
    val tier: SecurityTier,
    val hasRepeats: Boolean,
    val hasSequences: Boolean,
    val hasKeyboardPatterns: Boolean,
    val isDictionaryWord: Boolean,
    val crackTimeOnline: CrackTimeEstimate,
    val crackTimeOffline: CrackTimeEstimate,
    val crackTimeGpu: CrackTimeEstimate,
    val recommendations: List<Int>
) {
    companion object {
        val EMPTY = PasswordAnalysis(
            password = "",
            length = 0,
            hasUppercase = false,
            hasLowercase = false,
            hasDigits = false,
            hasSymbols = false,
            hasUnicodeSymbols = false,
            charsetSize = 0,
            shannonEntropy = 0.0,
            nistEntropy = 0.0,
            entropyBits = 0.0,
            score = 0,
            tier = SecurityTier.VERY_WEAK,
            hasRepeats = false,
            hasSequences = false,
            hasKeyboardPatterns = false,
            isDictionaryWord = false,
            crackTimeOnline = CrackTimeEstimate.instant(),
            crackTimeOffline = CrackTimeEstimate.instant(),
            crackTimeGpu = CrackTimeEstimate.instant(),
            recommendations = emptyList()
        )
    }
}
