package com.xk.passwordstrength.domain

import com.xk.passwordstrength.ui.theme.XKVeryStrong
import com.xk.passwordstrength.ui.theme.XKStrong
import com.xk.passwordstrength.ui.theme.XKMedium
import com.xk.passwordstrength.ui.theme.XKWeak
import com.xk.passwordstrength.ui.theme.XKVeryWeak
import androidx.compose.ui.graphics.Color

/**
 * Discrete security tiers ordered from weakest to strongest.
 */
enum class SecurityTier(val displayRes: Int, val color: androidx.compose.ui.graphics.Color) {
    VERY_WEAK(com.xk.passwordstrength.R.string.tier_very_weak, XKVeryWeak),
    WEAK(com.xk.passwordstrength.R.string.tier_weak, XKWeak),
    MEDIUM(com.xk.passwordstrength.R.string.tier_medium, XKMedium),
    STRONG(com.xk.passwordstrength.R.string.tier_strong, XKStrong),
    VERY_STRONG(com.xk.passwordstrength.R.string.tier_very_strong, XKVeryStrong);

    companion object {
        fun fromScore(score: Int): SecurityTier = when {
            score < 20 -> VERY_WEAK
            score < 40 -> WEAK
            score < 60 -> MEDIUM
            score < 80 -> STRONG
            else -> VERY_STRONG
        }
    }
}
