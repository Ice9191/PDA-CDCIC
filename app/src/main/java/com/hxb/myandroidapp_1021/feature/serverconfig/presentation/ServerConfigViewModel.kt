package com.hxb.myandroidapp_1021.feature.serverconfig.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.serverconfig.domain.enums.EServerConfigConnectionStatus
import com.hxb.myandroidapp_1021.feature.serverconfig.domain.model.MServerConfig
import com.hxb.myandroidapp_1021.feature.serverconfig.domain.repository.ServerConfigRepository
import com.hxb.myandroidapp_1021.feedback.business.serverconfig.ServerConfigFeedback
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ServerConfigViewModel @Inject constructor(
    private val serverConfigRepository: ServerConfigRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MServerConfigUiState())
    val uiState: StateFlow<MServerConfigUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val config = serverConfigRepository.loadConfig()
            _uiState.update { oldState ->
                oldState.copy(ipAddress = config.ipAddress, port = config.port)
            }
        }
    }

    fun onIpAddressChange(newIp: String) {
        _uiState.update { oldState ->
            oldState.copy(
                ipAddress = newIp,
                connectionStatus = EServerConfigConnectionStatus.UNTESTED,
                notificationMessage = null,
                saveErrorMessage = null
            )
        }
    }

    fun onPortChange(newPort: String) {
        _uiState.update { oldState ->
            oldState.copy(
                port = newPort,
                connectionStatus = EServerConfigConnectionStatus.UNTESTED,
                notificationMessage = null,
                saveErrorMessage = null
            )
        }
    }

    /**
     * 使用点击时的配置快照；请求期间修改了地址，则不能把旧结果当作新配置的连接结果
     */
    fun testConnection() {
        val state = _uiState.value
        if (!state.actionsEnabled) return
        val request = MServerConfig(state.ipAddress, state.port)
        if (!serverConfigRepository.isValidAddress(request)) {
            _uiState.update {
                it.copy(
                    connectionStatus = EServerConfigConnectionStatus.FAILURE,
                    notificationMessage = ServerConfigFeedback.INVALID_ADDRESS,
                    notificationId = it.notificationId + 1
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                isTesting = true,
                connectionStatus = EServerConfigConnectionStatus.TESTING,
                notificationMessage = null
            )
        }
        viewModelScope.launch {
            val errorMessage = serverConfigRepository.testConnection(request)
            _uiState.update { current ->
                val resultIsCurrent =
                    current.connectionStatus == EServerConfigConnectionStatus.TESTING
                val hasNewNotification = resultIsCurrent && errorMessage != null
                current.copy(
                    isTesting = false,
                    connectionStatus = when {
                        !resultIsCurrent -> EServerConfigConnectionStatus.UNTESTED
                        errorMessage == null -> EServerConfigConnectionStatus.SUCCESS
                        else -> EServerConfigConnectionStatus.FAILURE
                    },
                    notificationMessage = if (hasNewNotification) errorMessage else current.notificationMessage,
                    notificationId = current.notificationId + if (hasNewNotification) 1 else 0
                )
            }
        }
    }

    fun dismissNotification(notificationId: Int) {
        _uiState.update { current ->
            if (current.notificationId == notificationId) {
                current.copy(notificationMessage = null)
            } else {
                current
            }
        }
    }

    fun saveConfig(onSaveSuccess: () -> Unit) {
        val state = _uiState.value
        if (!state.actionsEnabled) return
        val config = MServerConfig(state.ipAddress, state.port)
        _uiState.update {
            it.copy(
                isSaving = true,
                saveErrorMessage = null,
                notificationMessage = null
            )
        }
        viewModelScope.launch {
            try {
                if (!serverConfigRepository.saveConfig(config)) {
                    _uiState.update { it.copy(saveErrorMessage = ServerConfigFeedback.INVALID_ADDRESS) }
                    return@launch
                }
                _uiState.update { it.copy(savedConfig = config) }
                onSaveSuccess()
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                _uiState.update {
                    it.copy(
                        notificationMessage = error.userMessage,
                        notificationId = it.notificationId + 1
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        notificationMessage = ServerConfigFeedback.SAVE_FAILED,
                        notificationId = it.notificationId + 1
                    )
                }
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }
}
