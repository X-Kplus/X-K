package com.xk.passwordstrength.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xk.passwordstrength.R
import com.xk.passwordstrength.data.AppSettings
import com.xk.passwordstrength.ui.components.SectionCard
import com.xk.passwordstrength.ui.components.XKLogo
import com.xk.passwordstrength.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val s = state.settings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            XKLogo(size = 44.dp)
            Spacer(Modifier.padding(8.dp))
            Column {
                Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.settings_subtitle), style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.height(20.dp))

        // Language
        SectionCard(title = stringResource(R.string.settings_language)) {
            Column(modifier = Modifier.selectableGroup()) {
                LanguageOption(stringResource(R.string.settings_language_english), s.language == AppSettings.LANG_EN) {
                    viewModel.setLanguage(AppSettings.LANG_EN)
                }
                LanguageOption(stringResource(R.string.settings_language_arabic), s.language == AppSettings.LANG_AR) {
                    viewModel.setLanguage(AppSettings.LANG_AR)
                }
                LanguageOption(stringResource(R.string.settings_language_french), s.language == AppSettings.LANG_FR) {
                    viewModel.setLanguage(AppSettings.LANG_FR)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Animation speed
        SectionCard(title = stringResource(R.string.settings_animation_speed)) {
            Column(modifier = Modifier.selectableGroup()) {
                RadioOption(stringResource(R.string.settings_anim_0_5x), s.animationSpeed == AppSettings.ANIM_HALF) {
                    viewModel.setAnimationSpeed(AppSettings.ANIM_HALF)
                }
                RadioOption(stringResource(R.string.settings_anim_1x), s.animationSpeed == AppSettings.ANIM_NORMAL) {
                    viewModel.setAnimationSpeed(AppSettings.ANIM_NORMAL)
                }
                RadioOption(stringResource(R.string.settings_anim_2x), s.animationSpeed == AppSettings.ANIM_DOUBLE) {
                    viewModel.setAnimationSpeed(AppSettings.ANIM_DOUBLE)
                }
                RadioOption(stringResource(R.string.settings_anim_off), s.animationSpeed == AppSettings.ANIM_OFF) {
                    viewModel.setAnimationSpeed(AppSettings.ANIM_OFF)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Haptics
        SectionCard(title = stringResource(R.string.settings_haptics_intensity)) {
            Column(modifier = Modifier.selectableGroup()) {
                RadioOption(stringResource(R.string.settings_haptics_low), s.hapticIntensity == AppSettings.HAPTIC_LOW) {
                    viewModel.setHapticIntensity(AppSettings.HAPTIC_LOW)
                }
                RadioOption(stringResource(R.string.settings_haptics_medium), s.hapticIntensity == AppSettings.HAPTIC_MEDIUM) {
                    viewModel.setHapticIntensity(AppSettings.HAPTIC_MEDIUM)
                }
                RadioOption(stringResource(R.string.settings_haptics_high), s.hapticIntensity == AppSettings.HAPTIC_HIGH) {
                    viewModel.setHapticIntensity(AppSettings.HAPTIC_HIGH)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Clipboard auto-clear
        SectionCard(title = stringResource(R.string.settings_clipboard)) {
            Column(modifier = Modifier.selectableGroup()) {
                RadioOption(stringResource(R.string.settings_clipboard_off), s.clipboardTimeoutSeconds == 0) {
                    viewModel.setClipboardTimeout(0)
                }
                RadioOption(stringResource(R.string.settings_clipboard_30s), s.clipboardTimeoutSeconds == 30) {
                    viewModel.setClipboardTimeout(30)
                }
                RadioOption(stringResource(R.string.settings_clipboard_60s), s.clipboardTimeoutSeconds == 60) {
                    viewModel.setClipboardTimeout(60)
                }
                RadioOption(stringResource(R.string.settings_clipboard_2m), s.clipboardTimeoutSeconds == 120) {
                    viewModel.setClipboardTimeout(120)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Privacy guard
        SectionCard(title = stringResource(R.string.settings_privacy_guard)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_privacy_guard),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = stringResource(R.string.settings_privacy_guard_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = s.privacyGuardEnabled,
                    onCheckedChange = viewModel::setPrivacyGuard
                )
            }
        }

        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun LanguageOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected, onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.padding(8.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun RadioOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected, onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.padding(8.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
