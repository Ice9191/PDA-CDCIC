package com.hxb.myandroidapp_1021.feature.tempreturn.presentation.confirm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.enums.ETempReturnDetailStatus
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.model.MTempReturnConfirmRequest
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.repository.TempReturnRepository
import com.hxb.myandroidapp_1021.feedback.business.tempreturn.TempReturnConfirmFeedback
import com.hxb.myandroidapp_1021.navigation.TempReturnConfirm
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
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
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                notify(error.userMessage)
            } catch (_: Exception) {
                notify(TempReturnConfirmFeedback.LOAD_FAILED)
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
            state.draftReturner.isBlank() -> TempReturnConfirmFeedback.RETURNER_REQUIRED
            state.draftReturnLocation.isBlank() -> TempReturnConfirmFeedback.RETURN_LOCATION_REQUIRED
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
            notify(TempReturnConfirmFeedback.REGISTER_INFO_REQUIRED)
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
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                _uiState.update { it.copy(isSubmitting = false) }
                notify(error.userMessage)
                return@launch
            } catch (_: Exception) {
                _uiState.update { it.copy(isSubmitting = false) }
                notify(TempReturnConfirmFeedback.SUBMIT_FAILED)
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
                    notificationMessage = TempReturnConfirmFeedback.CONFIRMED_PENDING_PUTAWAY,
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
