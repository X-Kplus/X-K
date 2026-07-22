package com.xk.passwordstrength.domain

/**
 * Produces actionable, localized recommendations based on a [PasswordAnalysis].
 * Returns a list of string resource ids to display (in priority order).
 */
object RecommendationsEngine {

    fun recommend(analysis: PasswordAnalysis): List<Int> {
        val recs = ArrayList<Int>()

        if (analysis.password.isEmpty()) {
            return listOf(com.xk.passwordstrength.R.string.rec_empty)
        }

        if (analysis.length < 12) {
            recs.add(com.xk.passwordstrength.R.string.rec_add_length)
        }
        if (!analysis.hasUppercase) recs.add(com.xk.passwordstrength.R.string.rec_add_uppercase)
        if (!analysis.hasLowercase) recs.add(com.xk.passwordstrength.R.string.rec_add_lowercase)
        if (!analysis.hasDigits) recs.add(com.xk.passwordstrength.R.string.rec_add_numbers)
        if (!analysis.hasSymbols) recs.add(com.xk.passwordstrength.R.string.rec_add_symbols)

        if (analysis.hasRepeats || analysis.hasSequences) {
            recs.add(com.xk.passwordstrength.R.string.rec_avoid_patterns)
        }
        if (analysis.isDictionaryWord) {
            recs.add(com.xk.passwordstrength.R.string.rec_avoid_dictionary)
        }
        if (analysis.hasKeyboardPatterns) {
            recs.add(com.xk.passwordstrength.R.string.rec_avoid_keyboard)
        }

        if (recs.isEmpty()) {
            recs.add(com.xk.passwordstrength.R.string.rec_all_good)
        }

        return recs
    }
}
