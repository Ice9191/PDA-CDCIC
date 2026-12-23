package com.hxb.myandroidapp_1021.feature.putaway.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.rfid.RfidScanSound
import com.hxb.myandroidapp_1021.core.rfid.RfidScanner
import com.hxb.myandroidapp_1021.core.rfid.enums.ScanInput
import com.hxb.myandroidapp_1021.core.scanner.BarcodeScanner
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayDetail
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayOrder
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayRequest
import com.hxb.myandroidapp_1021.feature.putaway.domain.repository.PutawayRepository
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class PutawayConfirmViewModel @Inject constructor(
    private val putawayRepository: PutawayRepository,
    private val rfidScanner: RfidScanner,
    private val barcodeScanner: BarcodeScanner,
    private val rfidScanSound: RfidScanSound,
    private val scanConfigRepository: ScanConfigRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PutawayConfirmUiState())
    val uiState: StateFlow<PutawayConfirmUiState> = _uiState.asStateFlow()

    private var details: List<PutawayDetail> = emptyList()
    private var orderNo: String? = null
    private var locationWarehouse: String? = null
    private var scannedRfids: Set<String> = emptySet()
    private var selectedLineNo: String? = null
    private var scanKeyJob: Job? = null
    private var scanJob: Job? = null
    private var putawayJob: Job? = null
    private var loadDetailsJob: Job? = null

    /**
     * 绑定当前上架单；列表+明细拆分模式下首次绑定单据时按单号向服务端拉取明细。
     */
    fun bindOrder(order: PutawayOrder?) {
        if (order == null) {
            loadDetailsJob?.cancel()
            orderNo = null
            details = emptyList()
            scannedRfids = emptySet()
            selectedLineNo = null
            _uiState.update {
                it.copy(
                    hasOrder = false,
                    isLoading = false,
                    loadError = null,
                    visibleDetails = emptyList(),
                    selectedDetail = null
                )
            }
            return
        }
        if (orderNo == order.orderNo) return
        stopRfidScan()
        putawayJob?.cancel()
        orderNo = order.orderNo
        details = emptyList()
        locationWarehouse = null
        scannedRfids = emptySet()
        selectedLineNo = null
        _uiState.update {
            it.copy(
                hasOrder = true,
                isLoading = true,
                loadError = null,
                scanQuery = "",
                visibleDetails = emptyList(),
                selectedDetail = null
            )
        }
        fetchOrderDetails(order.orderNo)
    }

    fun retryLoadDetails() {
        val currentOrderNo = orderNo ?: return
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        fetchOrderDetails(currentOrderNo)
    }

    private fun fetchOrderDetails(targetOrderNo: String) {
        loadDetailsJob?.cancel()
        loadDetailsJob = viewModelScope.launch {
            try {
                val loaded = putawayRepository.loadOrderDetails(targetOrderNo)
                if (orderNo != targetOrderNo) return@launch
                details = loaded.filterNot { it.isCompleted }
                _uiState.update { it.copy(isLoading = false, loadError = null) }
                refreshDetails()
            } catch (failure: CancellationException) {
                throw failure
            } catch (error: NetworkException) {
                if (orderNo != targetOrderNo) return@launch
                _uiState.update { it.copy(isLoading = false, loadError = error.userMessage) }
                showNotification(error.userMessage)
            } catch (failure: Exception) {
                if (orderNo != targetOrderNo) return@launch
                val message = failure.message ?: "上架明细加载失败，请重试"
                _uiState.update { it.copy(isLoading = false, loadError = message) }
                showNotification(message)
            }
        }
    }

    /**
     * 扫描/输入的货位码解析为仓库，用于过滤明细；输入已变化时丢弃旧的解析结果。
     */
    fun onScanQueryChange(value: String) {
        stopRfidScan()
        _uiState.update { it.copy(scanQuery = value) }
        locationWarehouse = null
        refreshDetails()
        viewModelScope.launch {
            val location = putawayRepository.validateLocation(value.trim())
            if (_uiState.value.scanQuery != value) return@launch
            locationWarehouse = location?.warehouse
            refreshDetails()
        }
    }

    fun startScanKeyListener(onPutawayConfirmed: (PutawayRequest) -> Boolean) {
        val previousListener = scanKeyJob
        if (previousListener?.isActive == true) return
        scanKeyJob = viewModelScope.launch {
            previousListener?.join()
            val soundRequests = Channel<Unit>(Channel.UNLIMITED)
            val soundPlayback = launch { rfidScanSound.playQueued(soundRequests) }
            val readerPreparation = launch {
                try {
                    rfidScanner.prepareReader()
                } catch (failure: CancellationException) {
                    throw failure
                } catch (failure: Exception) {
                    Log.w("PutawayConfirm", "预打开 RFID 读头失败，按键时将重试", failure)
                }
            }
            try {
                val config = scanConfigRepository.loadConfig()
                var activeInput: ScanInput? = null
                rfidScanner.scanKeyInput().collect { input ->
                    val previousScan = scanJob
                    when (input) {
                        ScanInput.RFID -> {
                            val isInventoryActive =
                                activeInput == ScanInput.RFID && previousScan?.isActive == true
                            // 按住读取期间忽略重复的按下事件
                            if (config.isHoldMode && isInventoryActive) {
                                return@collect
                            }
                            previousScan?.cancelAndJoin()
                            // 按键切换模式下再次按下时停止盘存
                            if (isInventoryActive) {
                                scanJob = null
                                activeInput = null
                                return@collect
                            }
                            activeInput = input
                            scanJob = this@launch.launch {
                                scanInventory { soundRequests.trySend(Unit) }
                            }
                        }

                        ScanInput.RFID_UP -> {
                            if (!config.isHoldMode || activeInput != ScanInput.RFID) {
                                return@collect
                            }
                            previousScan?.cancelAndJoin()
                            scanJob = null
                            activeInput = null
                        }

                        ScanInput.BARCODE -> {
                            previousScan?.cancelAndJoin()
                            activeInput = input
                            scanJob = this@launch.launch {
                                scanLocation(onPutawayConfirmed)
                            }
                        }
                    }
                }
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                showNotification(failure.message ?: "无法连接实体扫描键")
            } finally {
                soundPlayback.cancel()
                withContext(NonCancellable) {
                    scanJob?.cancelAndJoin()
                    scanJob = null
                    readerPreparation.cancelAndJoin()
                    rfidScanner.releaseReader()
                }
            }
        }
    }

    fun stopScanKeyListener() {
        scanKeyJob?.cancel()
    }

    /**
     * 持续盘存并标记读到的单件，待扫货位码后提交上架。
     */
    private suspend fun scanInventory(onItemScanned: () -> Unit) {
        if (putawayJob?.isActive == true) return
        val candidates = _uiState.value.visibleDetails
            .map { it.detail }
            .filter { !it.isCompleted && it.rfid !in scannedRfids }
            .map { it.rfid }
            .toSet()
        if (candidates.isEmpty()) return

        // 仅在成功标记一个待上架的单件时返回 true
        suspend fun matchRfid(epc: String): Boolean {
            val rfid = putawayRepository.findRfidByEpc(epc) ?: return false
            if (rfid !in candidates || rfid in scannedRfids) return false
            scannedRfids = scannedRfids + rfid
            refreshDetails()
            onItemScanned()
            return true
        }

        try {
            rfidScanner.scanEpcs(
                onMatch = ::matchRfid,
                onInventoryChanged = { active ->
                    _uiState.update { it.copy(isScanning = active) }
                }
            )
        } catch (failure: CancellationException) {
            throw failure
        } catch (failure: Exception) {
            showNotification(failure.message ?: "RFID 扫描失败")
        } finally {
            _uiState.update { it.copy(isScanning = false) }
        }
    }

    private suspend fun scanLocation(onPutawayConfirmed: (PutawayRequest) -> Boolean) {
        if (orderNo == null || putawayJob?.isActive == true) return
        val locationCode = try {
            barcodeScanner.scan {
                _uiState.update { it.copy(isScanning = true) }
            }
        } catch (failure: CancellationException) {
            throw failure
        } catch (failure: Exception) {
            showNotification(failure.message ?: "货位码扫描失败")
            return
        } finally {
            _uiState.update { it.copy(isScanning = false) }
        }
        if (locationCode == null) {
            showNotification("未读到货位码")
            return
        }
        submitScannedDetails(locationCode, onPutawayConfirmed)
    }

    /**
     * 只提交扫货位前已识别的待上架明细。成功一件移除一件，失败明细留在本单方便重试。
     */
    private fun submitScannedDetails(
        locationCode: String,
        onPutawayConfirmed: (PutawayRequest) -> Boolean
    ) {
        val candidates = details.filter { it.rfid in scannedRfids }
        if (candidates.isEmpty()) {
            showNotification("请先扫描待上架物资的 RFID")
            return
        }
        putawayJob = viewModelScope.launch {
            try {
                val operator = putawayRepository.loadOperator()
                var failedCount = 0
                for ((orderNo, _, lineNo, _, _, rfid) in candidates) {
                    val request = PutawayRequest(
                        orderNo,
                        lineNo,
                        rfid,
                        locationCode,
                        operator
                    )
                    if (putawayRepository.confirmPutaway(request) && onPutawayConfirmed(request)) {
                        details = details.filterNot { it.lineNo == lineNo }
                        scannedRfids = scannedRfids - rfid
                        if (selectedLineNo == lineNo) selectedLineNo = null
                        refreshDetails()
                    } else {
                        failedCount++
                    }
                }
                showNotification(if (failedCount == 0) "上架成功" else "$failedCount 件上架失败，请重试")
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                showNotification(failure.message ?: "上架失败，请重试")
            }
        }
    }

    private fun stopRfidScan() {
        scanJob?.cancel()
    }

    private fun showNotification(message: String) {
        _uiState.update {
            it.copy(notificationMessage = message, notificationId = it.notificationId + 1)
        }
    }

    /**
     * ToastNotification 自动消失后清除消息，并递增 id 以便下一次通知重新计时。
     */
    fun onNotificationDismiss() {
        _uiState.update {
            it.copy(
                notificationMessage = null,
                notificationId = it.notificationId + 1
            )
        }
    }

    fun selectDetail(lineNo: String) {
        selectedLineNo = lineNo
        refreshDetails()
    }

    fun clearSelectedDetail() {
        selectedLineNo = null
        refreshDetails()
    }

    /**
     * 统一计算可见明细、扫描状态和当前抽屉明细。
     */
    private fun refreshDetails() {
        val query = _uiState.value.scanQuery.trim()
        val visible = details
            .filter { matchesQuery(it, query) }
            .map(::toUi)
        val selected = details.firstOrNull { it.lineNo == selectedLineNo }?.let(::toUi)
        _uiState.update { it.copy(visibleDetails = visible, selectedDetail = selected) }
    }

    private fun toUi(detail: PutawayDetail): PutawayDetailUi = PutawayDetailUi(
        detail = detail,
        isScanned = detail.rfid in scannedRfids
    )

    private fun matchesQuery(detail: PutawayDetail, query: String): Boolean {
        if (query.isEmpty()) return true
        val textMatched =
            detail.orderNo.contains(query, true) ||
                    detail.lineNo.contains(query, true) ||
                    detail.rfid.contains(query, true) ||
                    detail.itemCode.contains(query, true) ||
                    detail.description.contains(query, true) ||
                    detail.warehouse.contains(query, true) ||
                    detail.batchNo.contains(query, true)
        return textMatched || locationWarehouse?.let { detail.warehouse == it } == true
    }

}
