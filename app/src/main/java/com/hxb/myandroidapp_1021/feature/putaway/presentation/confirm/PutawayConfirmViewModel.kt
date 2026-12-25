package com.hxb.myandroidapp_1021.feature.putaway.presentation.confirm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.rfid.RfidScanController
import com.hxb.myandroidapp_1021.core.rfid.RfidScanSound
import com.hxb.myandroidapp_1021.core.rfid.RfidScanner
import com.hxb.myandroidapp_1021.core.scanner.BarcodeScanner
import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayDetailStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayScanStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.repository.PutawayRepository
import com.hxb.myandroidapp_1021.feature.putaway.domain.usecase.MatchPutawayRfidUseCase
import com.hxb.myandroidapp_1021.feature.putaway.domain.usecase.SubmitPutawayUseCase
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import com.hxb.myandroidapp_1021.feedback.business.putaway.PutawayConfirmFeedback
import com.hxb.myandroidapp_1021.feedback.error.NetworkError
import com.hxb.myandroidapp_1021.feedback.other.ScannerException
import com.hxb.myandroidapp_1021.feedback.other.ServiceException
import com.hxb.myandroidapp_1021.navigation.PutawayConfirm
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PutawayConfirmViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val putawayRepository: PutawayRepository,
    private val matchPutawayRfid: MatchPutawayRfidUseCase,
    private val submitPutaway: SubmitPutawayUseCase,
    private val barcodeScanner: BarcodeScanner,
    rfidScanner: RfidScanner,
    rfidScanSound: RfidScanSound,
    scanConfigRepository: ScanConfigRepository
) : ViewModel() {
    private val orderNo = savedStateHandle.toRoute<PutawayConfirm>().orderNo
    private val _uiState = MutableStateFlow(MPutawayConfirmUiState())
    val uiState: StateFlow<MPutawayConfirmUiState> = _uiState.asStateFlow()
    private val scanner = RfidScanController(
        scope = viewModelScope,
        rfidScanner = rfidScanner,
        rfidScanSound = rfidScanSound,
        scanConfigRepository = scanConfigRepository,
        findRfidByEpc = { epc -> epc },
        onRfidMatched = ::markScannedRfid,
        canStartRfidScan = {
            val state = _uiState.value
            state.canScan && state.retryLocation == null &&
                    state.visibleDetails.any { !it.isCompleted && it.rfid !in state.scannedRfids }
        },
        onScanningChanged = { active -> _uiState.update { it.copy(readingRfid = active) } },
        onError = ::showNotification
    )

    init {
        loadDetails()
    }

    fun retryLoadDetails() {
        if (_uiState.value.loadError != null) loadDetails()
    }

    private fun loadDetails() {
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            try {
                val details = putawayRepository.loadOrderDetails(orderNo)
                _uiState.update { it.copy(isLoading = false, details = details) }
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                val message = if (failure is NetworkException) failure.userMessage
                else PutawayConfirmFeedback.LOAD_FAILED
                _uiState.update { it.copy(isLoading = false, loadError = message) }
                showNotification(message)
            }
        }
    }

    fun onScanQueryChange(value: String) {
        if (_uiState.value.isSubmitting) return
        scanner.stopScan()
        _uiState.update { it.copy(scanQuery = value) }
    }

    fun onFilterChange(filter: EPutawayScanStatus?) {
        if (_uiState.value.isSubmitting) return
        scanner.stopScan()
        _uiState.update { it.copy(filter = filter) }
    }

    fun startScanKeyListener() {
        scanner.startScanSound()
        scanner.startScanKeyListener barcode@{
            if (!_uiState.value.canScan) return@barcode
            scanner.launchBarcodeScan { awaitRfidReleased ->
                awaitRfidReleased()
                if (_uiState.value.canScan) scanLocation()
            }
        }
    }

    fun stopScanKeyListener() {
        scanner.stopScanKeyListener()
        scanner.stopScan()
        scanner.stopScanSound()
    }

    private fun markScannedRfid(rfid: String): Boolean {
        val state = _uiState.value
        if (!state.canScan || state.retryLocation != null) return false
        if (!matchPutawayRfid(state.visibleDetails, rfid, state.scannedRfids)) {
            return false
        }
        _uiState.update { it.copy(scannedRfids = it.scannedRfids + rfid) }
        return true
    }

    private suspend fun scanLocation() {
        val location = try {
            barcodeScanner.scan { _uiState.update { it.copy(readingLocation = true) } }
        } catch (failure: CancellationException) {
            throw failure
        } catch (failure: ScannerException) {
            showNotification(failure.userMessage)
            return
        } catch (_: Exception) {
            showNotification(PutawayConfirmFeedback.LOCATION_SCAN_FAILED)
            return
        } finally {
            _uiState.update { it.copy(readingLocation = false) }
        }
        if (location.isNullOrBlank()) {
            showNotification(PutawayConfirmFeedback.LOCATION_NOT_READ)
            return
        }
        val state = _uiState.value
        if (state.retryLocation != null && location != state.retryLocation) {
            showNotification(PutawayConfirmFeedback.locationChanged(location = state.retryLocation))
            return
        }
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            try {
                val results = submitPutaway(orderNo, location, state.details, state.scannedRfids)
                val confirmed = results.filter { it.success }.map { it.lineNo }.toSet()
                val failed = results.filterNot { it.success }
                val updated = state.details.map { detail ->
                    if (detail.lineNo in confirmed) detail.copy(status = EPutawayDetailStatus.COMPLETED) else detail
                }
                val pendingRfids = updated.filterNot { it.isCompleted }.map { it.rfid }.toSet()
                _uiState.update { current ->
                    current.copy(
                        details = updated,
                        scannedRfids = state.scannedRfids.intersect(pendingRfids),
                        hasSubmitted = current.hasSubmitted || confirmed.isNotEmpty(),
                        retryLocation = null
                    )
                }
                if (failed.isEmpty()) {
                    showNotification(PutawayConfirmFeedback.success(count = confirmed.size))
                } else {
                    val reasons = failed.joinToString("\n") {
                        PutawayConfirmFeedback.failureReason(
                            lineNo = it.lineNo,
                            reason = it.message
                        )
                    }
                    showNotification(
                        PutawayConfirmFeedback.partialSuccess(
                            successCount = confirmed.size,
                            failedCount = failed.size,
                            reasons = reasons
                        )
                    )
                }
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: ServiceException) {
                showNotification(failure.userMessage)
            } catch (failure: NetworkException) {
                // 响应不确定时保留原批次，只允许重扫相同货位
                if (failure !is NetworkException.Business && failure.type in setOf(
                        NetworkError.TIMEOUT, NetworkError.TRANSPORT, NetworkError.INVALID_RESPONSE,
                        NetworkError.SERVER_ERROR, NetworkError.SERVICE_UNAVAILABLE
                    )
                ) {
                    _uiState.update { it.copy(retryLocation = location) }
                    val hint = PutawayConfirmFeedback.retryLocation(location = location)
                    showNotification(failure.userMessageWithHint(hint))
                } else {
                    showNotification(failure.userMessage)
                }
            } catch (_: Exception) {
                showNotification(PutawayConfirmFeedback.SUBMIT_FAILED)
            } finally {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    private fun showNotification(message: String) {
        _uiState.update {
            it.copy(notificationMessage = message, notificationId = it.notificationId + 1)
        }
    }

    fun onNotificationDismiss() {
        _uiState.update { it.copy(notificationMessage = null) }
    }

    fun selectDetail(lineNo: String?) {
        _uiState.update { it.copy(selectedLineNo = lineNo) }
    }
}
