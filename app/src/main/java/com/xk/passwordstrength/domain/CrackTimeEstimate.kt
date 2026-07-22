package com.xk.passwordstrength.domain

/**
 * Human-readable crack time estimate with a localized string resource id and
 * formatted quantity argument (or null for "instant"/"eternity" labels).
 */
data class CrackTimeEstimate(
    val labelRes: Int,
    val quantity: String? = null
) {
    companion object {
        fun instant() = CrackTimeEstimate(com.xk.passwordstrength.R.string.crack_time_instant, null)
        fun eternity() = CrackTimeEstimate(com.xk.passwordstrength.R.string.crack_time_eternity, null)
        fun seconds(q: String) = CrackTimeEstimate(com.xk.passwordstrength.R.string.crack_time_seconds, q)
        fun minutes(q: String) = CrackTimeEstimate(com.xk.passwordstrength.R.string.crack_time_minutes, q)
        fun hours(q: String) = CrackTimeEstimate(com.xk.passwordstrength.R.string.crack_time_hours, q)
        fun days(q: String) = CrackTimeEstimate(com.xk.passwordstrength.R.string.crack_time_days, q)
        fun weeks(q: String) = CrackTimeEstimate(com.xk.passwordstrength.R.string.crack_time_weeks, q)
        fun months(q: String) = CrackTimeEstimate(com.xk.passwordstrength.R.string.crack_time_months, q)
        fun years(q: String) = CrackTimeEstimate(com.xk.passwordstrength.R.string.crack_time_years, q)
        fun centuries(q: String) = CrackTimeEstimate(com.xk.passwordstrength.R.string.crack_time_centuries, q)
        fun millennia(q: String) = CrackTimeEstimate(com.xk.passwordstrength.R.string.crack_time_millennia, q)
    }
}
