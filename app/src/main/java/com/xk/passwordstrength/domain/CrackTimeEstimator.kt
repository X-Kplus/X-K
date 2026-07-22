package com.xk.passwordstrength.domain

import kotlin.math.ln
import kotlin.math.log2

/**
 * Estimates crack times for three attacker profiles based on entropy bits.
 *
 * The average number of guesses required to crack a password with E bits of entropy
 * is 2^(E-1) (assuming uniform random guessing and the attacker finds it on average).
 *
 * Attack rates:
 *  - Online throttled attack: 1,000 guesses/sec
 *  - Offline fast hash attack: 10,000,000,000 (1e10) guesses/sec
 *  - High-end GPU / ASIC array: 100,000,000,000 (1e11) guesses/sec
 *
 * Result times are returned as localized CrackTimeEstimate values.
 */
object CrackTimeEstimator {

    private const val ONLINE_RATE = 1_000L
    private const val OFFLINE_RATE = 10_000_000_000L
    private const val GPU_RATE = 100_000_000_000L

    private const val SECONDS_PER_MINUTE = 60.0
    private const val SECONDS_PER_HOUR = 3600.0
    private const val SECONDS_PER_DAY = 86_400.0
    private const val SECONDS_PER_WEEK = 604_800.0
    private const val SECONDS_PER_MONTH = 2_628_000.0
    private const val SECONDS_PER_YEAR = 31_536_000.0
    private const val SECONDS_PER_CENTURY = 3_153_600_000.0
    private const val SECONDS_PER_MILLENNIUM = 31_536_000_000.0
    private const val ETERNITY_THRESHOLD_SECONDS = 1e18

    fun estimateOnline(entropyBits: Double): CrackTimeEstimate =
        formatSeconds(timeInSeconds(entropyBits, ONLINE_RATE))

    fun estimateOffline(entropyBits: Double): CrackTimeEstimate =
        formatSeconds(timeInSeconds(entropyBits, OFFLINE_RATE))

    fun estimateGpu(entropyBits: Double): CrackTimeEstimate =
        formatSeconds(timeInSeconds(entropyBits, GPU_RATE))

    private fun timeInSeconds(entropyBits: Double, rate: Long): Double {
        if (entropyBits <= 0) return 0.0
        if (entropyBits > 200) return ETERNITY_THRESHOLD_SECONDS
        // Average guesses = 2^(E-1)
        val guesses = Math.pow(2.0, entropyBits - 1)
        val seconds = guesses / rate
        return if (seconds > ETERNITY_THRESHOLD_SECONDS) ETERNITY_THRESHOLD_SECONDS else seconds
    }

    private fun formatSeconds(seconds: Double): CrackTimeEstimate {
        if (seconds < 0.001) return CrackTimeEstimate.instant()
        if (seconds >= ETERNITY_THRESHOLD_SECONDS) return CrackTimeEstimate.eternity()

        return when {
            seconds < SECONDS_PER_MINUTE -> CrackTimeEstimate.seconds(formatCount(seconds))
            seconds < SECONDS_PER_HOUR -> CrackTimeEstimate.minutes(formatCount(seconds / SECONDS_PER_MINUTE))
            seconds < SECONDS_PER_DAY -> CrackTimeEstimate.hours(formatCount(seconds / SECONDS_PER_HOUR))
            seconds < SECONDS_PER_WEEK -> CrackTimeEstimate.days(formatCount(seconds / SECONDS_PER_DAY))
            seconds < SECONDS_PER_MONTH -> CrackTimeEstimate.weeks(formatCount(seconds / SECONDS_PER_WEEK))
            seconds < SECONDS_PER_YEAR -> CrackTimeEstimate.months(formatCount(seconds / SECONDS_PER_MONTH))
            seconds < SECONDS_PER_CENTURY -> CrackTimeEstimate.years(formatCount(seconds / SECONDS_PER_YEAR))
            seconds < SECONDS_PER_MILLENNIUM -> CrackTimeEstimate.centuries(formatCount(seconds / SECONDS_PER_CENTURY))
            else -> CrackTimeEstimate.millennia(formatCount(seconds / SECONDS_PER_MILLENNIUM))
        }
    }

    private fun formatCount(value: Double): String {
        val v = value.toLong().coerceAtLeast(1)
        return if (v < 1000) v.toString()
        else String.format("%,d", v)
    }
}
