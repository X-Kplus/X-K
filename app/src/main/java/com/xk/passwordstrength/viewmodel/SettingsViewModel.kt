package com.xk.passwordstrength.viewmodel

import com.xk.passwordstrength.data.AppSettings
import com.xk.passwordstrength.data.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings.DEFAULT
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsDataStore.settings.collect { s ->
                _uiState.update { it.copy(settings = s) }
            }
        }
    }

    fun setLanguage(value: Int) {
        viewModelScope.launch { settingsDataStore.setLanguage(value) }
    }

    fun setAnimationSpeed(value: Int) {
        viewModelScope.launch { settingsDataStore.setAnimationSpeed(value) }
    }

    fun setHapticIntensity(value: Int) {
        viewModelScope.launch { settingsDataStore.setHapticIntensity(value) }
    }

    fun setClipboardTimeout(value: Int) {
        viewModelScope.launch { settingsDataStore.setClipboardTimeout(value) }
    }

    fun setPrivacyGuard(value: Boolean) {
        viewModelScope.launch { settingsDataStore.setPrivacyGuard(value) }
    }
}
