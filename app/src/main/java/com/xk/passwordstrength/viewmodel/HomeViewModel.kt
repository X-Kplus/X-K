package com.xk.passwordstrength.viewmodel

import com.xk.passwordstrength.data.SettingsDataStore
import com.xk.passwordstrength.security.ClipboardManagerWrapper
import com.xk.passwordstrength.data.PasswordHistoryRepository
import com.xk.passwordstrength.domain.PasswordAnalysis
import com.xk.passwordstrength.domain.PasswordAnalyzer
import com.xk.passwordstrength.domain.RecommendationsEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val password: String = "",
    val analysis: PasswordAnalysis = PasswordAnalysis.EMPTY,
    val recommendations: List<Int> = emptyList(),
    val showPassword: Boolean = false,
    val copied: Boolean = false,
    val saved: Boolean = false,
    val clipboardTimeoutSeconds: Int = 60
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val analyzer: PasswordAnalyzer,
    private val historyRepository: PasswordHistoryRepository,
    private val clipboardManager: ClipboardManagerWrapper,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsDataStore.settings.collect { s ->
                _uiState.update { it.copy(clipboardTimeoutSeconds = s.clipboardTimeoutSeconds) }
            }
        }
    }

    fun onPasswordChange(password: String) {
        val analysis = analyzer.analyze(password)
        val recs = RecommendationsEngine.recommend(analysis)
        _uiState.update {
            it.copy(
                password = password,
                analysis = analysis,
                recommendations = recs,
                copied = false,
                saved = false
            )
        }
    }

    fun toggleShowPassword() {
        _uiState.update { it.copy(showPassword = !it.showPassword) }
    }

    fun copyPassword() {
        val pw = _uiState.value.password
        if (pw.isEmpty()) return
        clipboardManager.copyWithAutoClear(pw, _uiState.value.clipboardTimeoutSeconds)
        _uiState.update { it.copy(copied = true) }
    }

    fun saveToHistory(categoryLabel: String) {
        val state = _uiState.value
        if (state.password.isEmpty()) return
        viewModelScope.launch {
            historyRepository.save(
                password = state.password,
                score = state.analysis.score,
                tier = state.analysis.tier.name,
                entropyBits = state.analysis.entropyBits,
                categoryLabel = categoryLabel
            )
            _uiState.update { it.copy(saved = true) }
        }
    }

    fun clearInput() {
        _uiState.update { HomeUiState(clipboardTimeoutSeconds = it.clipboardTimeoutSeconds) }
    }

    fun resetFlags() {
        _uiState.update { it.copy(copied = false, saved = false) }
    }
}
