package com.hxb.myandroidapp_1021.feature.scanconfig.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigEpcMatch
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import com.hxb.myandroidapp_1021.feedback.business.scanconfig.ScanConfigFeedback
import com.hxb.myandroidapp_1021.feedback.other.StorageException
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ScanConfigViewModel @Inject constructor(
    private val scanConfigRepository: ScanConfigRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MScanConfigUiState())
    val uiState: StateFlow<MScanConfigUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val form = MScanConfigForm(scanConfigRepository.loadConfig())
                _uiState.update { it.copy(form = form, isLoaded = true) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: StorageException) {
                notify(error.userMessage)
            } catch (_: Exception) {
                notify(ScanConfigFeedback.LOAD_FAILED)
            }
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index, notificationMessage = null) }
    }

    fun changeForm(form: MScanConfigForm) {
        if (!_uiState.value.canSave) return
        _uiState.update { it.copy(form = form, notificationMessage = null) }
    }

    // 将表单恢复为默认值
    fun restoreDefaults() {
        changeForm(MScanConfigForm())
    }

    fun onSaveClick(onSaveSuccess: () -> Unit) {
        val state = _uiState.value
        if (!state.canSave) return

        val form = state.form
        val error = validateFilters(form)
        if (error != null) {
            _uiState.update { it.copy(selectedTab = 1) }
            notify(error)
            return
        }

        _uiState.update { it.copy(isSaving = true, notificationMessage = null) }
        viewModelScope.launch {
            try {
                scanConfigRepository.saveConfig(form.toConfig())
                onSaveSuccess()
            } catch (error: CancellationException) {
                throw error
            } catch (error: StorageException) {
                notify(error.userMessage)
            } catch (_: Exception) {
                notify(ScanConfigFeedback.SAVE_FAILED)
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun dismissNotification() {
        _uiState.update { it.copy(notificationMessage = null) }
    }

    // 只校验当前生效的过滤项，单次读取时保留连续读取的次数设置
    private fun validateFilters(form: MScanConfigForm): String? {
        val config = form.config
        if (form.continuous && config.countEnabled && (form.minCount.toIntOrNull() ?: 0) < 2) {
            return ScanConfigFeedback.MIN_COUNT_INVALID
        }
        if (!config.epcEnabled) return null
        if (!config.epcPattern.matches(Regex("[0-9A-Fa-f]+"))) {
            return ScanConfigFeedback.EPC_PATTERN_INVALID
        }
        if (form.epcLength.isEmpty()) return null
        val length = form.epcLength.toIntOrNull()
        if (length == null || length < 1) return ScanConfigFeedback.EPC_LENGTH_INVALID
        if (length < config.epcPattern.length ||
            (config.epcMatch == EScanConfigEpcMatch.EXACT && length != config.epcPattern.length)
        ) {
            return ScanConfigFeedback.EPC_LENGTH_MISMATCH
        }
        return null
    }

    private fun notify(message: String) {
        _uiState.update {
            it.copy(notificationMessage = message, notificationId = it.notificationId + 1)
        }
    }
}
