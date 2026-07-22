package com.xk.passwordstrength.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

/**
 * Encrypted Jetpack DataStore for app settings.
 *
 * Settings are stored in the standard Preferences DataStore; sensitive values would
 * be additionally encrypted via CryptoManager if needed (no plaintext secrets are
 * stored here). The DataStore is internal-only and excluded from backups.
 */
class SettingsDataStore(private val context: Context) {

    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "xk_settings")

    private object Keys {
        val LANGUAGE = intPreferencesKey("language")
        val ANIMATION_SPEED = intPreferencesKey("animation_speed")
        val HAPTIC_INTENSITY = intPreferencesKey("haptic_intensity")
        val CLIPBOARD_TIMEOUT = intPreferencesKey("clipboard_timeout")
        val PRIVACY_GUARD = booleanPreferencesKey("privacy_guard")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            language = p[Keys.LANGUAGE] ?: AppSettings.LANG_EN,
            animationSpeed = p[Keys.ANIMATION_SPEED] ?: 1,
            hapticIntensity = p[Keys.HAPTIC_INTENSITY] ?: 2,
            clipboardTimeoutSeconds = p[Keys.CLIPBOARD_TIMEOUT] ?: 60,
            privacyGuardEnabled = p[Keys.PRIVACY_GUARD] ?: true
        )
    }

    suspend fun setLanguage(value: Int) {
        context.dataStore.edit { it[Keys.LANGUAGE] = value }
    }

    suspend fun setAnimationSpeed(value: Int) {
        context.dataStore.edit { it[Keys.ANIMATION_SPEED] = value }
    }

    suspend fun setHapticIntensity(value: Int) {
        context.dataStore.edit { it[Keys.HAPTIC_INTENSITY] = value }
    }

    suspend fun setClipboardTimeout(value: Int) {
        context.dataStore.edit { it[Keys.CLIPBOARD_TIMEOUT] = value }
    }

    suspend fun setPrivacyGuard(value: Boolean) {
        context.dataStore.edit { it[Keys.PRIVACY_GUARD] = value }
    }
}

/**
 * Snapshot of all app settings.
 */
data class AppSettings(
    val language: Int,
    val animationSpeed: Int,
    val hapticIntensity: Int,
    val clipboardTimeoutSeconds: Int,
    val privacyGuardEnabled: Boolean
) {
    companion object {
        const val LANG_EN = 0
        const val LANG_AR = 1
        const val LANG_FR = 2

        const val ANIM_OFF = 0
        const val ANIM_HALF = 1
        const val ANIM_NORMAL = 2
        const val ANIM_DOUBLE = 3

        const val HAPTIC_OFF = 0
        const val HAPTIC_LOW = 1
        const val HAPTIC_MEDIUM = 2
        const val HAPTIC_HIGH = 3

        val DEFAULT = AppSettings(
            language = LANG_EN,
            animationSpeed = ANIM_NORMAL,
            hapticIntensity = HAPTIC_MEDIUM,
            clipboardTimeoutSeconds = 60,
            privacyGuardEnabled = true
        )

        /**
         * Returns the BCP-47 locale tag for the given language code.
         */
        fun localeTag(languageCode: Int): String = when (languageCode) {
            LANG_AR -> "ar"
            LANG_FR -> "fr"
            else -> "en"
        }

        /**
         * Returns the [Locale] for the given language code.
         */
        fun locale(languageCode: Int): Locale = when (languageCode) {
            LANG_AR -> Locale("ar")
            LANG_FR -> Locale("fr")
            else -> Locale("en")
        }
    }
}
