package com.hxb.myandroidapp_1021.feature.otherputaway.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.rfid.RfidScanController
import com.hxb.myandroidapp_1021.core.rfid.RfidScanSound
import com.hxb.myandroidapp_1021.core.rfid.RfidScanner
import com.hxb.myandroidapp_1021.core.rfid.enums.ScanInput
import com.hxb.myandroidapp_1021.core.scanner.BarcodeScanner
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.OtherPutawayBatchConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.OtherPutawayConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.OtherPutawayOrder
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.PutawayDetailStatus
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.repository.OtherPutawayRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * 其他上架扫描状态管理；支持 RFID 扫描、人工读取以及单条/批量上架确认，成功后回写列表。
 */
@HiltViewModel
class OtherPutawayScanViewModel @Inject constructor(
    private val otherPutawayRepository: OtherPutawayRepository,
    rfidScanner: RfidScanner,
    private val barcodeScanner: BarcodeScanner,
    rfidScanSound: RfidScanSound
) : ViewModel() {

    private val _uiState = MutableStateFlow(OtherPutawayScanUiState())
    val uiState: StateFlow<OtherPutawayScanUiState> = _uiState.asStateFlow()

    // 复用通用 RFID 扫描控制器管理盘存、提示音、实体键与光学扫码互斥
    private val rfidScanController = RfidScanController(
        scope = viewModelScope,
        rfidScanner = rfidScanner,
        rfidScanSound = rfidScanSound,
        findRfidByEpc = otherPutawayRepository::findRfidByEpc,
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

    /**
     * 进入扫描页时装载列表选中的单据，先停止上一单残留扫描，只保留待上架明细。
     */
    fun selectOrder(order: OtherPutawayOrder) {
        stopScan()
        val pendingDetails = order.details.filter { it.status == PutawayDetailStatus.PENDING }
        _uiState.value = OtherPutawayScanUiState(
            order = order,
            tools = pendingDetails.map { it.toScanItem() }
        )
    }

    /**
     * 点击明细打开单条上架抽屉：仅待上架明细可操作，打开前先停止 RFID 盘存，实际货位不预填。
     */
    fun selectTool(lineNo: Int) {
        val state = _uiState.value
        if (state.isSubmitting || state.showBatchPutawayDialog) return
        val tool = state.tools.firstOrNull { it.lineNo == lineNo } ?: return
        stopScan()
        _uiState.update {
            it.copy(
                selectedLineNo = tool.lineNo,
                showConfirmDrawer = true,
                draftLocation = "",
                submitError = null
            )
        }
    }

    /**
     * 打开批量上架弹窗：仅当已读取列表非空且页面空闲时打开，打开前先停止 RFID 盘存。
     */
    fun openBatchPutawayDialog() {
        val state = _uiState.value
        if (state.order == null || state.isSubmitting || state.showConfirmDrawer || state.readList.isEmpty()) {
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
        _uiState.update { it.copy(draftLocation = value, submitError = null) }
    }

    /**
     * 收起单条上架抽屉；取消未完成的货位码扫码，提交进行中不允许关闭。
     */
    fun dismissConfirmDrawer() {
        stopScan()
        if (_uiState.value.isSubmitting) return
        _uiState.update {
            it.copy(
                showConfirmDrawer = false,
                selectedLineNo = null,
                draftLocation = "",
                submitError = null
            )
        }
    }

    /**
     * 关闭批量上架弹窗；取消未完成的货位码扫码，提交进行中不允许关闭。
     */
    fun dismissBatchPutawayDialog() {
        stopScan()
        if (_uiState.value.isSubmitting) return
        _uiState.update {
            it.copy(
                showBatchPutawayDialog = false,
                draftLocation = "",
                submitError = null
            )
        }
    }

    /**
     * 提交单件上架：校验读取状态与实际货位后调用仓库，成功后移除该明细并提示上架成功。
     * TODO: 字段未确定：实际货位校验规则与提交成功后的库存流转待后端确认。
     */
    fun confirmPutaway(onSuccess: (OtherPutawayOrder) -> Unit) {
        val state = _uiState.value
        val order = state.order ?: return
        val tool = state.selectedTool ?: return
        if (state.isSubmitting) return
        if (!tool.isRead) {
            _uiState.update { it.copy(submitError = "请先完成该器具的 RFID 核对") }
            return
        }
        val location = state.draftLocation.trim()
        if (location.isEmpty()) {
            _uiState.update { it.copy(submitError = "请扫描或输入实际货位码") }
            return
        }
        submitPutawayLines(
            order = order,
            lineNos = setOf(tool.lineNo),
            location = location,
            successMessage = "上架成功",
            onSuccess = onSuccess
        ) {
            otherPutawayRepository.submitPutaway(
                OtherPutawayConfirmRequest(
                    putawayOrderNo = order.putawayOrderNo,
                    lineNo = tool.lineNo,
                    rfid = tool.rfid,
                    locationCode = location
                )
            )
        }
    }

    /**
     * 批量提交已读取的待上架明细到同一实际货位，成功后同步更新明细与单据进度。
     * TODO: 字段未确定：批量上架接口字段名与响应结构待后端确认。
     */
    fun confirmBatchPutaway(onSuccess: (OtherPutawayOrder) -> Unit) {
        val state = _uiState.value
        val order = state.order ?: return
        val targets = state.readList
        if (state.isSubmitting || targets.isEmpty()) return
        val location = state.draftLocation.trim()
        if (location.isEmpty()) {
            _uiState.update { it.copy(submitError = "请扫描或输入实际货位码") }
            return
        }
        val lineNos = targets.map { it.lineNo }
        submitPutawayLines(
            order = order,
            lineNos = lineNos.toSet(),
            location = location,
            successMessage = "已上架 ${targets.size} 件工具",
            onSuccess = onSuccess
        ) {
            otherPutawayRepository.submitBatchPutaway(
                OtherPutawayBatchConfirmRequest(
                    putawayOrderNo = order.putawayOrderNo,
                    lineNos = lineNos,
                    rfids = targets.map { it.rfid },
                    locationCode = location
                )
            )
        }
    }

    /**
     * 统一处理单条和批量上架的提交状态切换、失败回显及成功后本地列表与单据回写。
     */
    private fun submitPutawayLines(
        order: OtherPutawayOrder,
        lineNos: Set<Int>,
        location: String,
        successMessage: String,
        onSuccess: (OtherPutawayOrder) -> Unit,
        submitRequest: suspend () -> Boolean
    ) {
        // 开始提交即停止扫码，避免迟到结果改动已提交的货位
        stopScan()
        _uiState.update { it.copy(isSubmitting = true, submitError = null) }
        viewModelScope.launch {
            val success = submitRequest()
            if (!success) {
                _uiState.update { it.copy(isSubmitting = false, submitError = "提交失败，请重试") }
                return@launch
            }
            val updatedOrder = order.markPutaway(lineNos, location)
            _uiState.update { current ->
                current.copy(
                    order = updatedOrder,
                    tools = current.tools.filterNot { item -> item.lineNo in lineNos },
                    selectedLineNo = null,
                    showConfirmDrawer = false,
                    showBatchPutawayDialog = false,
                    draftLocation = "",
                    isSubmitting = false,
                    submitError = null,
                    notificationMessage = successMessage,
                    notificationId = current.notificationId + 1
                )
            }
            onSuccess(updatedOrder)
        }
    }

    /**
     * 人工读取页整批切换读取状态，并同步更新读取时间。
     */
    fun toggleRead(lineNos: Set<Int>) {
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

    /**
     * RFID 按钮：空闲时开始盘存，盘存中再次点击停止。
     */
    fun toggleRfidScan() {
        rfidScanController.toggleRfidScan()
    }

    /**
     * 停止扫描：取消盘存和货位码扫码任务，读头释放和按钮恢复由控制器完成。
     */
    fun stopScan() {
        rfidScanController.stopScan()
    }

    /**
     * 扫描页恢复时启动提示音队列并在首次播放前预加载。
     */
    fun startScanSound() {
        rfidScanController.startScanSound()
    }

    /**
     * 扫描页暂停或销毁时释放提示音队列与播放器。
     */
    fun stopScanSound() {
        rfidScanController.stopScanSound()
    }

    /**
     * 监听东集实体扫描键，按当前抽屉/弹窗状态分流 RFID 与条码输入。
     */
    fun startScanKeyListener() {
        rfidScanController.startScanKeyListener { input ->
            if (_uiState.value.isLocationConfirmOpen) {
                if (input == ScanInput.BARCODE) startDraftLocationScan()
            } else if (input == ScanInput.RFID) {
                rfidScanController.toggleRfidScan()
            }
        }
    }

    /**
     * 注销实体键监听；监听失败只提示，不影响屏幕按钮的扫描。
     */
    fun stopScanKeyListener() {
        rfidScanController.stopScanKeyListener()
    }

    /**
     * 确认抽屉或批量弹窗内按条码键：光学扫码读到的任意非空码直接写入当前实际货位字段。
     */
    private fun startDraftLocationScan() {
        val state = _uiState.value
        if (!state.isLocationConfirmOpen || state.isSubmitting) return
        val isDrawerTarget = state.showConfirmDrawer
        val lineNo = if (isDrawerTarget) state.selectedLineNo ?: return else null
        rfidScanController.launchBarcodeScan { awaitRfidReleased ->
            try {
                _uiState.update { it.copy(isLocationScanning = true) }
                awaitRfidReleased()
                val code = try {
                    barcodeScanner.scan {}
                } catch (failure: CancellationException) {
                    throw failure
                } catch (failure: Exception) {
                    if (isLocationScanTargetShown(isDrawerTarget, lineNo)) {
                        showNotification(failure.message ?: "货位码扫描失败")
                    }
                    return@launchBarcodeScan
                }
                if (!isLocationScanTargetShown(isDrawerTarget, lineNo)) return@launchBarcodeScan
                if (code == null) {
                    showNotification("未读到货位码")
                    return@launchBarcodeScan
                }
                onDraftLocationChange(code)
            } finally {
                _uiState.update { it.copy(isLocationScanning = false) }
            }
        }
    }

    /**
     * 货位码输入界面是否仍是启动扫码时的目标：关闭、切换明细或已开始提交都视为失效。
     */
    private fun isLocationScanTargetShown(isDrawerTarget: Boolean, lineNo: Int?): Boolean {
        val state = _uiState.value
        if (state.isSubmitting) return false
        return if (isDrawerTarget) {
            state.showConfirmDrawer && state.selectedLineNo == lineNo
        } else {
            state.showBatchPutawayDialog
        }
    }

    /**
     * 只标记当前单据里未读且 RFID 匹配的待上架明细并记录读取时间；确认弹窗打开或提交中忽略。
     */
    private fun markScannedRfid(rfid: String): Boolean {
        val state = _uiState.value
        if (state.isLocationConfirmOpen || state.isSubmitting) return false
        val target = state.tools.firstOrNull { !it.isRead && it.rfid == rfid } ?: return false
        val readDate = now()
        _uiState.update { current ->
            current.copy(
                tools = current.tools.map { tool ->
                    if (tool.lineNo == target.lineNo) tool.copy(isRead = true, readDate = readDate)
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
