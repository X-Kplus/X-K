package com.xk.passwordstrength

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.xk.passwordstrength.data.AppSettings
import com.xk.passwordstrength.data.SettingsDataStore
import com.xk.passwordstrength.ui.XKApp
import com.xk.passwordstrength.ui.theme.XKTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // Apply FLAG_SECURE early to prevent screenshots / recents preview.
        val initialSettings = runBlocking { settingsDataStore.settings.first() }
        applyPrivacyGuard(initialSettings.privacyGuardEnabled)

        setContent {
            val settingsState = settingsDataStore.settings.collectAsState(initial = initialSettings)
            val settings by remember { settingsState }

            // Re-apply FLAG_SECURE reactively.
            applyPrivacyGuard(settings.privacyGuardEnabled)

            // Re-apply locale direction (Arabic uses RTL).
            AppLocaleWrapper(languageCode = settings.language) {
                XKTheme(
                    animationSpeed = settings.toAnimationSpeedFloat(),
                    hapticIntensity = settings.hapticIntensity
                ) {
                    XKApp()
                }
            }
        }
    }

    private fun applyPrivacyGuard(enabled: Boolean) {
        if (enabled) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private fun AppSettings.toAnimationSpeedFloat(): Float = when (animationSpeed) {
        AppSettings.ANIM_OFF -> 0f
        AppSettings.ANIM_HALF -> 0.5f
        AppSettings.ANIM_NORMAL -> 1f
        AppSettings.ANIM_DOUBLE -> 2f
        else -> 1f
    }
}
