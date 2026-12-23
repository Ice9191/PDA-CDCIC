package com.hxb.myandroidapp_1021.feature.tempborrow.presentation.confirm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowDetailStatus
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowStatus
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowConfirmRequest
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.repository.TempBorrowRepository
import com.hxb.myandroidapp_1021.navigation.TempBorrowConfirm
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TempBorrowConfirmViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: TempBorrowRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MTempBorrowConfirmUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    init {
        val orderNo = savedStateHandle.toRoute<TempBorrowConfirm>().orderNo
        viewModelScope.launch {
            try {
                val order = repository.loadOrder(orderNo)
                _uiState.update {
                    it.copy(order = order)
                }
            } catch (error: NetworkException) {
                notify(error.userMessage)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun confirmLine(lineNo: Int, onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isSubmitting) return
        val order = state.order ?: return
        val line = order.details.firstOrNull {
            it.lineNo == lineNo && it.status == ETempBorrowDetailStatus.PENDING
        } ?: return
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val updated = try {
                repository.confirm(
                    MTempBorrowConfirmRequest(orderNo = order.orderNo, lineNo = line.lineNo, rfid = line.rfid)
                )
            } catch (error: NetworkException) {
                _uiState.update { it.copy(isSubmitting = false) }
                notify(error.userMessage)
                return@launch
            }
            _uiState.update {
                it.copy(
                    order = updated,
                    isSubmitting = false,
                    notificationMessage = if (updated.status == ETempBorrowStatus.BORROWED) {
                        "已确认借出，已自动生成临时归还单"
                    } else {
                        "已确认借出"
                    },
                    notificationId = it.notificationId + 1
                )
            }
            onSuccess()
        }
    }

    fun dismissNotification() {
        _uiState.update {
            it.copy(notificationMessage = null, notificationId = it.notificationId + 1)
        }
    }

    private fun notify(message: String) {
        _uiState.update {
            it.copy(notificationMessage = message, notificationId = it.notificationId + 1)
        }
    }

}
