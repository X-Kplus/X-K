package com.xk.passwordstrength.viewmodel

import com.xk.passwordstrength.data.SettingsDataStore
import com.xk.passwordstrength.domain.GeneratorConfig
import com.xk.passwordstrength.domain.PasswordGenerator
import com.xk.passwordstrength.security.ClipboardManagerWrapper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GeneratorUiState(
    val config: GeneratorConfig = GeneratorConfig(),
    val generatedPassword: String = "",
    val batchResults: List<String> = emptyList(),
    val batchMode: Boolean = false,
    val batchCount: Int = 5,
    val error: String? = null,
    val copiedIndex: Int = -1,
    val savedIndex: Int = -1,
    val clipboardTimeoutSeconds: Int = 60
)

@HiltViewModel
class GeneratorViewModel @Inject constructor(
    private val generator: PasswordGenerator,
    private val clipboardManager: ClipboardManagerWrapper,
    private val historyRepository: com.xk.passwordstrength.data.PasswordHistoryRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(GeneratorUiState())
    val uiState: StateFlow<GeneratorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsDataStore.settings.collect { s ->
                _uiState.update { it.copy(clipboardTimeoutSeconds = s.clipboardTimeoutSeconds) }
            }
        }
    }

    fun updateConfig(update: (GeneratorConfig) -> GeneratorConfig) {
        _uiState.update { it.copy(config = update(it.config)) }
    }

    fun setLength(length: Int) {
        _uiState.update { it.copy(config = it.config.copy(length = length)) }
    }

    fun toggleUppercase() {
        _uiState.update { it.copy(config = it.config.copy(includeUppercase = !it.config.includeUppercase)) }
    }

    fun toggleLowercase() {
        _uiState.update { it.copy(config = it.config.copy(includeLowercase = !it.config.includeLowercase)) }
    }

    fun toggleNumbers() {
        _uiState.update { it.copy(config = it.config.copy(includeNumbers = !it.config.includeNumbers)) }
    }

    fun toggleSymbols() {
        _uiState.update { it.copy(config = it.config.copy(includeSymbols = !it.config.includeSymbols)) }
    }

    fun toggleExcludeSimilar() {
        _uiState.update { it.copy(config = it.config.copy(excludeSimilar = !it.config.excludeSimilar)) }
    }

    fun toggleExcludeAmbiguous() {
        _uiState.update { it.copy(config = it.config.copy(excludeAmbiguous = !it.config.excludeAmbiguous)) }
    }

    fun setBatchMode(enabled: Boolean) {
        _uiState.update { it.copy(batchMode = enabled) }
    }

    fun setBatchCount(count: Int) {
        _uiState.update { it.copy(batchCount = count.coerceIn(1, 50)) }
    }

    fun generate() {
        val state = _uiState.value
        val config = state.config
        if (!config.includeUppercase && !config.includeLowercase &&
            !config.includeNumbers && !config.includeSymbols
        ) {
            _uiState.update { it.copy(error = "NO_CHARSET") }
            return
        }
        _uiState.update { it.copy(error = null) }

        if (state.batchMode) {
            val results = generator.generateBatch(config, state.batchCount)
            _uiState.update { it.copy(batchResults = results, generatedPassword = results.firstOrNull() ?: "") }
        } else {
            val pw = generator.generate(config)
            _uiState.update { it.copy(generatedPassword = pw, batchResults = emptyList()) }
        }
    }

    fun copy(index: Int) {
        val state = _uiState.value
        val pw = if (state.batchMode && index in state.batchResults.indices) {
            state.batchResults[index]
        } else if (index == -1) {
            state.generatedPassword
        } else return

        clipboardManager.copyWithAutoClear(pw, state.clipboardTimeoutSeconds)
        _uiState.update { it.copy(copiedIndex = index) }
    }

    fun save(index: Int) {
        val state = _uiState.value
        val pw = if (state.batchMode && index in state.batchResults.indices) {
            state.batchResults[index]
        } else if (index == -1) {
            state.generatedPassword
        } else return
        if (pw.isEmpty()) return

        viewModelScope.launch {
            historyRepository.save(
                password = pw,
                score = 0,
                tier = "STRONG",
                entropyBits = 0.0,
                categoryLabel = "Generated"
            )
            _uiState.update { it.copy(savedIndex = index) }
        }
    }

    fun resetFlags() {
        _uiState.update { it.copy(copiedIndex = -1, savedIndex = -1) }
    }
}
