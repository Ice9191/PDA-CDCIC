package com.hxb.myandroidapp_1021.feature.returns.presentation.scan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.rfid.RfidScanController
import com.hxb.myandroidapp_1021.core.rfid.RfidScanSound
import com.hxb.myandroidapp_1021.core.rfid.RfidScanner
import com.hxb.myandroidapp_1021.core.scanner.BarcodeScanner
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnDetail
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnOrder
import com.hxb.myandroidapp_1021.feature.returns.domain.repository.ReturnRepository
import com.hxb.myandroidapp_1021.feature.returns.domain.usecase.MatchReturnRfidUseCase
import com.hxb.myandroidapp_1021.feature.returns.domain.usecase.SubmitReturnUseCase
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import com.hxb.myandroidapp_1021.navigation.ReturnScan
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.hxb.myandroidapp_1021.feedback.business.returns.ReturnScanFeedback
import com.hxb.myandroidapp_1021.feedback.other.ScannerException
import com.hxb.myandroidapp_1021.feedback.other.ServiceException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ReturnScanViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val matchRfid: MatchReturnRfidUseCase,
    private val submit: SubmitReturnUseCase,
    private val returnRepository: ReturnRepository,
    rfidScanner: RfidScanner,
    private val barcodeScanner: BarcodeScanner,
    rfidScanSound: RfidScanSound,
    scanConfigRepository: ScanConfigRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MReturnScanUiState())
    val uiState: StateFlow<MReturnScanUiState> = _uiState.asStateFlow()

    private val rfidScanController = RfidScanController(
        scope = viewModelScope,
        rfidScanner = rfidScanner,
        rfidScanSound = rfidScanSound,
        scanConfigRepository = scanConfigRepository,
        findRfidByEpc = returnRepository::findRfidByEpc,
        onRfidMatched = ::markScannedRfid,
        canStartRfidScan = {
            val state = _uiState.value
            state.order != null && !state.isLocationConfirmOpen && !state.isSubmitting
        },
        onScanningChanged = { scanning ->
            _uiState.update { it.copy(isScanning = scanning) }
        },
        onError = ::showNotification
    )

    init {
        val orderNo = savedStateHandle.toRoute<ReturnScan>().orderNo
        viewModelScope.launch {
            try {
                val order = returnRepository.loadOrder(orderNo)
                val tools = order.details.filter { !it.isPutaway }.map { it.toScanItem() }
                _uiState.update { it.copy(order = order, tools = tools) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                showNotification(error.userMessage)
            } catch (_: Exception) {
                showNotification(ReturnScanFeedback.LOAD_FAILED)
            }
        }
    }

    private fun MReturnDetail.toScanItem() = MReturnToolScanItem(
        lineNo = lineNo,
        description = description,
        itemCode = itemCode,
        rfid = rfid,
        unit = unit,
        actualLocation = actualLocation,
        status = status
    )

    fun selectTool(lineNo: Int) {
        val state = _uiState.value
        if (state.isSubmitting || state.showBatchPutawayDialog) return
        val tool = state.tools.firstOrNull { it.lineNo == lineNo } ?: return
        if (!tool.canPutaway) return
        stopScan()
        _uiState.update {
            it.copy(
                selectedLineId = lineNo,
                showConfirmDrawer = true,
                draftLocation = "",
                submitError = null
            )
        }
    }

    fun openBatchPutawayDialog() {
        val state = _uiState.value
        if (state.order == null || state.isSubmitting || state.showConfirmDrawer || state.readPutawayTools.isEmpty()) {
            return
        }
        stopScan()
        _uiState.update {
            it.copy(
                showBatchPutawayDialog = true,
                draftLocation = "",
                submitError = null
            )
        }
    }

    fun onDraftLocationChange(value: String) {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(draftLocation = value) }
    }

    fun dismissConfirmDrawer() {
        stopScan()
        _uiState.update { state ->
            if (state.isSubmitting) {
                state
            } else {
                state.copy(
                    showConfirmDrawer = false,
                    selectedLineId = null,
                    draftLocation = "",
                    submitError = null
                )
            }
        }
    }

    fun dismissBatchPutawayDialog() {
        stopScan()
        _uiState.update { state ->
            if (state.isSubmitting) {
                state
            } else {
                state.copy(
                    showBatchPutawayDialog = false,
                    draftLocation = "",
                    submitError = null
                )
            }
        }
    }

    fun confirmPutaway(onSuccess: () -> Unit) {
        val state = _uiState.value
        val order = state.order ?: return
        val tool = state.selectedTool ?: return
        val location = state.draftLocation.trim()
        if (state.isSubmitting || !tool.canPutaway || location.isBlank()) return
        if (!tool.isRead) {
            _uiState.update { it.copy(submitError = ReturnScanFeedback.RFID_CHECK_REQUIRED) }
            return
        }
        submitPutawayLines(
            order = order,
            lineNos = setOf(tool.lineNo),
            location = location,
            successMessage = ReturnScanFeedback.SUCCESS,
            onSuccess = onSuccess
        )
    }

    fun confirmBatchPutaway(onSuccess: () -> Unit) {
        val state = _uiState.value
        val order = state.order ?: return
        val targets = state.readPutawayTools
        val location = state.draftLocation.trim()
        if (state.isSubmitting || targets.isEmpty() || location.isBlank()) return
        val lineNos = targets.map { it.lineNo }
        submitPutawayLines(
            order = order,
            lineNos = lineNos.toSet(),
            location = location,
            successMessage = ReturnScanFeedback.batchSuccess(count = targets.size),
            onSuccess = onSuccess
        )
    }

    private fun submitPutawayLines(
        order: MReturnOrder,
        lineNos: Set<Int>,
        location: String,
        successMessage: String,
        onSuccess: () -> Unit
    ) {
        stopScan()
        _uiState.update { it.copy(isSubmitting = true, submitError = null) }
        viewModelScope.launch {
            val updatedOrder = try {
                submit(order, lineNos, location)
            } catch (error: CancellationException) {
                throw error
            } catch (error: ServiceException) {
                _uiState.update { it.copy(isSubmitting = false, submitError = error.userMessage) }
                return@launch
            } catch (error: NetworkException) {
                _uiState.update { it.copy(isSubmitting = false, submitError = error.userMessage) }
                return@launch
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submitError = ReturnScanFeedback.SUBMIT_FAILED
                    )
                }
                return@launch
            }
            // 仅保留行号与 RFID 均未变化的待上架行的本次读签状态
            _uiState.update { current ->
                val previousByLine = current.tools.associateBy { it.lineNo }
                current.copy(
                    order = updatedOrder,
                    tools = updatedOrder.details.filter { !it.isPutaway }.map { detail ->
                        val previous =
                            previousByLine[detail.lineNo]?.takeIf { it.rfid == detail.rfid }
                        detail.toScanItem().copy(
                            isRead = previous?.isRead == true,
                            readDate = previous?.readDate.orEmpty()
                        )
                    },
                    showConfirmDrawer = false,
                    showBatchPutawayDialog = false,
                    selectedLineId = null,
                    draftLocation = "",
                    isSubmitting = false,
                    submitError = null,
                    notificationMessage = successMessage,
                    notificationId = current.notificationId + 1
                )
            }
            onSuccess()
        }
    }

    fun onNotificationDismiss() {
        _uiState.update {
            it.copy(
                notificationMessage = null,
                notificationId = it.notificationId + 1
            )
        }
    }

    private fun now(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    fun toggleRead(lineNos: Set<Int>) {
        val current = _uiState.value
        if (current.isSubmitting || current.isLocationConfirmOpen) return
        val readDate = now()
        _uiState.update { state ->
            state.copy(
                tools = state.tools.map { tool ->
                    if (tool.lineNo !in lineNos) {
                        tool
                    } else {
                        tool.copy(
                            isRead = !tool.isRead,
                            readDate = if (tool.isRead) "" else readDate
                        )
                    }
                }
            )
        }
    }

    fun toggleRfidScan() {
        rfidScanController.toggleRfidScan()
    }

    fun stopScan() {
        rfidScanController.stopScan()
    }

    fun startScanSound() {
        rfidScanController.startScanSound()
    }

    fun stopScanSound() {
        rfidScanController.stopScanSound()
    }

    fun startScanKeyListener() {
        rfidScanController.startScanKeyListener(
            onBarcodeKey = ::startDraftLocationScan
        )
    }

    fun stopScanKeyListener() {
        rfidScanController.stopScanKeyListener()
    }

    private fun startDraftLocationScan() {
        val state = _uiState.value
        if (!state.isLocationConfirmOpen || state.isSubmitting) return
        val isDrawerTarget = state.showConfirmDrawer
        val lineNo = if (isDrawerTarget) state.selectedLineId ?: return else null
        rfidScanController.launchBarcodeScan { awaitRfidReleased ->
            try {
                _uiState.update { it.copy(isLocationScanning = true) }
                awaitRfidReleased()
                val code = try {
                    barcodeScanner.scan {}
                } catch (failure: CancellationException) {
                    throw failure
                } catch (failure: ScannerException) {
                    if (isLocationScanTargetShown(isDrawerTarget, lineNo)) {
                        showNotification(failure.userMessage)
                    }
                    return@launchBarcodeScan
                } catch (_: Exception) {
                    if (isLocationScanTargetShown(isDrawerTarget, lineNo)) {
                        showNotification(ReturnScanFeedback.LOCATION_SCAN_FAILED)
                    }
                    return@launchBarcodeScan
                }
                if (!isLocationScanTargetShown(isDrawerTarget, lineNo)) return@launchBarcodeScan
                if (code == null) {
                    showNotification(ReturnScanFeedback.LOCATION_NOT_READ)
                    return@launchBarcodeScan
                }
                onDraftLocationChange(code)
            } finally {
                _uiState.update { it.copy(isLocationScanning = false) }
            }
        }
    }

    private fun isLocationScanTargetShown(isDrawerTarget: Boolean, lineNo: Int?): Boolean {
        val state = _uiState.value
        if (state.isSubmitting) return false
        return if (isDrawerTarget) {
            state.showConfirmDrawer && state.selectedLineId == lineNo
        } else {
            state.showBatchPutawayDialog
        }
    }

    private fun markScannedRfid(rfid: String): Boolean {
        val state = _uiState.value
        if (state.isLocationConfirmOpen || state.isSubmitting) return false
        val order = state.order ?: return false
        val lineNo =
            matchRfid(order, rfid, state.readList.map { it.lineNo }.toSet()) ?: return false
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
}
