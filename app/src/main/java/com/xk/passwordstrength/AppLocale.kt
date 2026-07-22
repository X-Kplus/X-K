package com.xk.passwordstrength

import android.content.res.Configuration
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.xk.passwordstrength.data.AppSettings
import java.util.Locale

/**
 * Provides RTL/LTR layout direction based on the active locale tag.
 * Arabic ("ar") uses RTL; English and French use LTR.
 *
 * Also creates a localized Android [Configuration] so that string resources resolve
 * to the selected language at runtime (no app restart required).
 */
@Composable
fun AppLocaleWrapper(
    languageCode: Int,
    content: @Composable () -> Unit
) {
    val locale = AppSettings.locale(languageCode)
    val direction = if (languageCode == AppSettings.LANG_AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    val currentConfig = LocalConfiguration.current
    val newConfig = Configuration(currentConfig).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            setLocale(locale)
        } else {
            @Suppress("DEPRECATION")
            this.locale = locale
        }
        setLayoutDirection(locale)
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides direction,
        LocalConfiguration provides newConfig
    ) {
        content()
    }
}

/**
 * Resolves the locale used by the platform to pick the right string resources.
 */
fun appLocaleForLanguageCode(code: Int): Locale = AppSettings.locale(code)
