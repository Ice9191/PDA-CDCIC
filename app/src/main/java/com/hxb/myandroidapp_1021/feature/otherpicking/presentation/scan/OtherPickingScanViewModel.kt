package com.hxb.myandroidapp_1021.feature.otherpicking.presentation.scan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.rfid.RfidScanController
import com.hxb.myandroidapp_1021.core.rfid.RfidScanSound
import com.hxb.myandroidapp_1021.core.rfid.RfidScanner
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingDetailStatus
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingDetail
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.repository.OtherPickingRepository
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.usecase.MatchOtherPickingRfidUseCase
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.usecase.SubmitOtherPickingUseCase
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import com.hxb.myandroidapp_1021.navigation.OtherPickingScan
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.hxb.myandroidapp_1021.feedback.business.otherpicking.OtherPickingScanFeedback
import com.hxb.myandroidapp_1021.feedback.other.ServiceException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class OtherPickingScanViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val matchRfid: MatchOtherPickingRfidUseCase,
    private val submit: SubmitOtherPickingUseCase,
    private val otherPickingRepository: OtherPickingRepository,
    rfidScanner: RfidScanner,
    rfidScanSound: RfidScanSound,
    scanConfigRepository: ScanConfigRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MOtherPickingScanUiState())
    val uiState: StateFlow<MOtherPickingScanUiState> = _uiState.asStateFlow()

    private val rfidScanController = RfidScanController(
        scope = viewModelScope,
        rfidScanner = rfidScanner,
        rfidScanSound = rfidScanSound,
        scanConfigRepository = scanConfigRepository,
        findRfidByEpc = otherPickingRepository::findRfidByEpc,
        onRfidMatched = ::markScannedRfid,
        canStartRfidScan = {
            val state = _uiState.value
            state.order?.closed == false && !state.showConfirmDrawer && !state.isSubmitting
        },
        onScanningChanged = { scanning ->
            _uiState.update { it.copy(isScanning = scanning) }
        },
        onError = ::showNotification
    )

    init {
        val orderNo = savedStateHandle.toRoute<OtherPickingScan>().orderNo
        viewModelScope.launch {
            try {
                val order = otherPickingRepository.loadOrder(orderNo)
                val tools = order.details.filter { it.status == EOtherPickingDetailStatus.UNPICKED }.map { it.toScanItem() }
                _uiState.update { it.copy(order = order, tools = tools) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                showNotification(error.userMessage)
            } catch (_: Exception) {
                showNotification(OtherPickingScanFeedback.LOAD_FAILED)
            }
        }
    }

    private fun MOtherPickingDetail.toScanItem() = MOtherPickingToolScanItem(
        lineNo = lineNo,
        rfid = rfid,
        itemCode = itemCode,
        description = description,
        unit = unit,
        batchNo = batchNo,
        warehouse = warehouse,
        location = location
    )

    fun toggleRead(lineNos: Set<Int>) {
        val current = _uiState.value
        if (current.isSubmitting || current.showConfirmDrawer) return
        if (lineNos.isEmpty()) return
        val readTime = now()
        _uiState.update { state ->
            state.copy(
                tools = state.tools.map { tool ->
                    if (tool.lineNo in lineNos) {
                        tool.copy(
                            isRead = !tool.isRead,
                            readDate = if (tool.isRead) "" else readTime
                        )
                    } else {
                        tool
                    }
                }
            )
        }
    }

    fun openConfirmDrawer() {
        stopRfidScan()
        val state = _uiState.value
        if (state.isSubmitting || state.submitSucceeded || state.readList.isEmpty()) return
        _uiState.update {
            it.copy(
                showConfirmDrawer = true,
                submitSucceeded = false,
                submitError = null
            )
        }
    }

    fun dismissConfirmDrawer() {
        if (_uiState.value.isSubmitting || _uiState.value.submitSucceeded) return
        _uiState.update { it.copy(showConfirmDrawer = false, submitError = null) }
    }

    fun submitBatch() {
        val state = _uiState.value
        val order = state.order ?: return
        if (!state.showConfirmDrawer || state.isSubmitting || state.submitSucceeded) return
        val lineNos = state.readList.map { it.lineNo }.toSet()
        if (lineNos.isEmpty()) return
        _uiState.update { it.copy(isSubmitting = true, submitError = null) }
        viewModelScope.launch {
            try {
                val updated = submit(order, lineNos)
                _uiState.update { it.copy(order = updated, submitSucceeded = true) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: ServiceException) {
                _uiState.update { it.copy(submitError = error.userMessage) }
            } catch (error: NetworkException) {
                _uiState.update { it.copy(submitError = error.userMessage) }
            } catch (_: Exception) {
                _uiState.update { it.copy(submitError = OtherPickingScanFeedback.SUBMIT_FAILED) }
            } finally {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    fun finishSubmit() {
        _uiState.update { current ->
            current.copy(
                showConfirmDrawer = false,
                submitSucceeded = false,
                tools = current.tools.filterNot { it.isRead }
            )
        }
    }

    fun toggleRfidScan() {
        rfidScanController.toggleRfidScan()
    }

    fun stopRfidScan() {
        rfidScanController.stopScan()
    }

    fun startScanSound() {
        rfidScanController.startScanSound()
    }

    fun stopScanSound() {
        rfidScanController.stopScanSound()
    }

    fun startScanKeyListener() {
        rfidScanController.startScanKeyListener()
    }

    fun stopScanKeyListener() {
        rfidScanController.stopScanKeyListener()
    }

    private fun markScannedRfid(rfid: String): Boolean {
        val state = _uiState.value
        if (state.showConfirmDrawer || state.isSubmitting) return false
        val order = state.order ?: return false
        val lineNo = matchRfid(order, rfid, state.readList.map { it.lineNo }.toSet()) ?: return false
        val readDate = now()
        _uiState.update { current ->
            current.copy(
                tools = current.tools.map { tool ->
                    if (tool.lineNo == lineNo) tool.copy(isRead = true, readDate = readDate)
                    else tool
                }
            )
        }
        return true
    }

    private fun showNotification(message: String) {
        _uiState.update {
            it.copy(notificationMessage = message, notificationId = it.notificationId + 1)
        }
    }

    fun onNotificationDismiss() {
        _uiState.update {
            it.copy(notificationMessage = null, notificationId = it.notificationId + 1)
        }
    }

    private fun now(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
}
