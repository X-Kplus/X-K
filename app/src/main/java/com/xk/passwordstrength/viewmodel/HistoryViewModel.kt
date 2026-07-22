package com.xk.passwordstrength.viewmodel

import com.xk.passwordstrength.data.HistoryEntry
import com.xk.passwordstrength.data.PasswordHistoryRepository
import com.xk.passwordstrength.security.ClipboardManagerWrapper
import com.xk.passwordstrength.data.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val entries: List<HistoryEntry> = emptyList(),
    val query: String = "",
    val filterTier: String? = null,
    val clipboardTimeoutSeconds: Int = 60,
    val deletedId: Long = -1L
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: PasswordHistoryRepository,
    private val clipboardManager: ClipboardManagerWrapper,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsDataStore.settings.collect { s ->
                _uiState.update { it.copy(clipboardTimeoutSeconds = s.clipboardTimeoutSeconds) }
            }
        }
        viewModelScope.launch {
            historyRepository.observeAll().collect { entries ->
                _uiState.update { it.copy(entries = entries) }
            }
        }
    }

    fun setQuery(q: String) {
        _uiState.update { it.copy(query = q) }
        viewModelScope.launch {
            if (q.isBlank()) {
                historyRepository.observeAll().collect { entries ->
                    _uiState.update { it.copy(entries = entries) }
                }
            } else {
                historyRepository.search(q).collect { entries ->
                    _uiState.update { it.copy(entries = entries) }
                }
            }
        }
    }

    fun setFilterTier(tier: String?) {
        _uiState.update { it.copy(filterTier = tier) }
        viewModelScope.launch {
            if (tier == null) {
                historyRepository.observeAll().collect { entries ->
                    _uiState.update { it.copy(entries = entries) }
                }
            } else {
                historyRepository.observeByTier(tier).collect { entries ->
                    _uiState.update { it.copy(entries = entries) }
                }
            }
        }
    }

    fun copyPassword(entry: HistoryEntry) {
        clipboardManager.copyWithAutoClear(entry.password, _uiState.value.clipboardTimeoutSeconds)
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteById(id)
            _uiState.update { it.copy(deletedId = id) }
        }
    }

    fun deleteAll() {
        viewModelScope.launch {
            historyRepository.deleteAll()
        }
    }

    fun resetDeletedFlag() {
        _uiState.update { it.copy(deletedId = -1L) }
    }
}
