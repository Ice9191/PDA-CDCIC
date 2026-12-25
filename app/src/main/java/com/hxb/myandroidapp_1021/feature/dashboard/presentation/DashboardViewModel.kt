package com.hxb.myandroidapp_1021.feature.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.dashboard.domain.repository.DashboardRepository
import com.hxb.myandroidapp_1021.feature.login.domain.repository.LoginRepository
import com.hxb.myandroidapp_1021.feedback.business.dashboard.DashboardFeedback
import com.hxb.myandroidapp_1021.feedback.error.NetworkError
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val loginRepository: LoginRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MDashboardUiState())
    val uiState: StateFlow<MDashboardUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        if (_uiState.value.isLoading || _uiState.value.isLoggingOut) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        loadJob = viewModelScope.launch {
            try {
                val res = dashboardRepository.loadDashboard()
                _uiState.update {
                    it.copy(
                        user = res,
                        serverConnected = true
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                _uiState.update {
                    it.copy(
                        serverConnected = error is NetworkException.Http ||
                                error is NetworkException.Business ||
                                error.type == NetworkError.INVALID_RESPONSE,
                        errorMessage = error.userMessage
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        serverConnected = false,
                        errorMessage = DashboardFeedback.LOAD_FAILED
                    )
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onLogout() {
        if (_uiState.value.isLoggingOut) return
        _uiState.update { it.copy(isLoggingOut = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                loginRepository.logout()
                loadJob?.cancel()
                _uiState.update { it.copy(user = null) }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = DashboardFeedback.LOGOUT_FAILED) }
            } finally {
                _uiState.update { it.copy(isLoggingOut = false) }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
