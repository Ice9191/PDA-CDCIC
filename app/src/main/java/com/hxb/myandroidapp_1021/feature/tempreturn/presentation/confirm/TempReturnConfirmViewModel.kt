package com.hxb.myandroidapp_1021.feature.tempreturn.presentation.confirm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.enums.ETempReturnDetailStatus
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.model.MTempReturnConfirmRequest
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.repository.TempReturnRepository
import com.hxb.myandroidapp_1021.navigation.TempReturnConfirm
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TempReturnConfirmViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: TempReturnRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MTempReturnConfirmUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    init {
        val orderNo = savedStateHandle.toRoute<TempReturnConfirm>().orderNo
        viewModelScope.launch {
            try {
                val order = repository.loadOrder(orderNo)
                _uiState.update {
                    it.copy(
                        order = order,
                        returner = order.returner,
                        workOrderNo = order.workOrderNo,
                        returnLocation = order.returnLocation,
                        remark = order.remark
                    )
                }
            } catch (error: NetworkException) {
                notify(error.userMessage)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun openInfoDialog() {
        if (_uiState.value.isSubmitting) return
        _uiState.update {
            it.copy(
                infoDialogVisible = true,
                infoError = null,
                draftReturner = it.returner,
                draftWorkOrderNo = it.workOrderNo,
                draftReturnLocation = it.returnLocation,
                draftRemark = it.remark
            )
        }
    }

    fun onDraftReturnerChange(value: String) {
        _uiState.update { it.copy(draftReturner = value, infoError = null) }
    }

    fun onDraftWorkOrderNoChange(value: String) {
        _uiState.update { it.copy(draftWorkOrderNo = value, infoError = null) }
    }

    fun onDraftReturnLocationChange(value: String) {
        _uiState.update { it.copy(draftReturnLocation = value, infoError = null) }
    }

    fun onDraftRemarkChange(value: String) {
        _uiState.update { it.copy(draftRemark = value, infoError = null) }
    }

    fun confirmInfo() {
        val state = _uiState.value
        val error = when {
            state.draftReturner.isBlank() -> "请填写归还人"
            state.draftReturnLocation.isBlank() -> "请填写归还库位"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(infoError = error) }
            return
        }
        _uiState.update {
            it.copy(
                returner = it.draftReturner.trim(),
                workOrderNo = it.draftWorkOrderNo.trim(),
                returnLocation = it.draftReturnLocation.trim(),
                remark = it.draftRemark.trim(),
                infoDialogVisible = false,
                infoError = null
            )
        }
    }

    fun dismissInfoDialog() {
        _uiState.update { it.copy(infoDialogVisible = false, infoError = null) }
    }

    fun confirmLine(lineNo: Int, onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isSubmitting) return
        val order = state.order ?: return
        if (state.returner.isBlank() || state.returnLocation.isBlank()) {
            notify("请先登记归还信息")
            return
        }
        val line = order.details.firstOrNull {
            it.lineNo == lineNo && it.status == ETempReturnDetailStatus.PENDING
        } ?: return
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val updated = try {
                repository.confirm(
                    MTempReturnConfirmRequest(
                        orderNo = order.orderNo,
                        lineNo = line.lineNo,
                        rfid = line.rfid,
                        returner = state.returner,
                        workOrderNo = state.workOrderNo,
                        returnLocation = state.returnLocation,
                        remark = state.remark
                    )
                )
            } catch (error: NetworkException) {
                _uiState.update { it.copy(isSubmitting = false) }
                notify(error.userMessage)
                return@launch
            }
            _uiState.update {
                it.copy(
                    order = updated,
                    returner = updated.returner,
                    workOrderNo = updated.workOrderNo,
                    returnLocation = updated.returnLocation,
                    remark = updated.remark,
                    isSubmitting = false,
                    notificationMessage = "已确认归还，器具待上架",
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
