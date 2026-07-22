package com.xk.passwordstrength.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.intl.Locale

// Strict dark-only color scheme — no light fallback.
private val XKDarkColorScheme = darkColorScheme(
    primary = XKPrimary,
    onPrimary = XKTextPrimary,
    primaryContainer = XKPrimary,
    onPrimaryContainer = XKTextPrimary,
    secondary = XKSecondary,
    onSecondary = XKBackground,
    secondaryContainer = XKSurface,
    onSecondaryContainer = XKTextPrimary,
    tertiary = XKSecondary,
    onTertiary = XKBackground,
    background = XKBackground,
    onBackground = XKTextPrimary,
    surface = XKSurface,
    onSurface = XKTextPrimary,
    surfaceVariant = XKSurfaceVariant,
    onSurfaceVariant = XKTextSecondary,
    surfaceTint = XKPrimary,
    outline = XKBorder,
    outlineVariant = XKBorder,
    error = XKVeryWeak,
    onError = XKTextPrimary,
    errorContainer = XKVeryWeak,
    onErrorContainer = XKTextPrimary
)

/**
 * Animation speed multiplier applied across animated UI elements.
 * 0f disables animation, 0.5f slows down, 1f is default, 2f speeds up.
 */
val LocalAnimationSpeed = staticCompositionLocalOf { 1f }

/**
 * Haptic feedback intensity (0 = off, 1 = low, 2 = medium, 3 = high).
 */
val LocalHapticIntensity = staticCompositionLocalOf { 2 }

@Composable
fun XKTheme(
    animationSpeed: Float = 1f,
    hapticIntensity: Int = 2,
    content: @Composable () -> Unit
) {
    // Strict dark mode — isSystemInDarkTheme() is intentionally ignored.
    @Suppress("UNUSED_VARIABLE") val dark = isSystemInDarkTheme()

    CompositionLocalProvider(
        LocalAnimationSpeed provides animationSpeed,
        LocalHapticIntensity provides hapticIntensity
    ) {
        MaterialTheme(
            colorScheme = XKDarkColorScheme,
            typography = XKTypography,
            shapes = XKShapes,
            content = content
        )
    }
}

/**
 * Helper to resolve the current locale for localization-aware formatting.
 */
object XKLocale {
    val current: Locale
        @Composable get() = Locale.current
}
