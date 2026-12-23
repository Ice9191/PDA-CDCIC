package com.hxb.myandroidapp_1021.feature.otherpicking.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.rfid.RfidScanController
import com.hxb.myandroidapp_1021.core.rfid.RfidScanSound
import com.hxb.myandroidapp_1021.core.rfid.RfidScanner
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.OtherPickingConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.OtherPickingOrder
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.PickingDetailStatus
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.repository.OtherPickingRepository
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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
 * 其他拣选扫描页状态管理；RFID 扫描、人工拣选、本批次提交和进度回写都在这里完成。
 */
@HiltViewModel
class OtherPickingScanViewModel @Inject constructor(
    private val otherPickingRepository: OtherPickingRepository,
    rfidScanner: RfidScanner,
    rfidScanSound: RfidScanSound,
    scanConfigRepository: ScanConfigRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OtherPickingScanUiState())
    val uiState: StateFlow<OtherPickingScanUiState> = _uiState.asStateFlow()

    // 复用通用 RFID 扫描控制器管理盘存、提示音与实体键监听
    private val rfidScanController = RfidScanController(
        scope = viewModelScope,
        rfidScanner = rfidScanner,
        rfidScanSound = rfidScanSound,
        scanConfigRepository = scanConfigRepository,
        findRfidByEpc = otherPickingRepository::findRfidByEpc,
        onRfidMatched = ::markScannedRfid,
        canStartRfidScan = {
            val state = _uiState.value
            state.order != null && !state.showConfirmDrawer && !state.isSubmitting
        },
        onScanningChanged = { scanning ->
            _uiState.update { it.copy(isScanning = scanning) }
        },
        onError = ::showNotification
    )

    /**
     * 接收列表页选中的单据，先停止上一单残留盘存，只保留待拣选明细。
     */
    fun selectOrder(order: OtherPickingOrder) {
        stopRfidScan()
        _uiState.value = OtherPickingScanUiState(
            order = order,
            tools = order.details
                .filter { it.status == PickingDetailStatus.UNPICKED }
                .map { detail ->
                    OtherPickingToolScanItem(
                        lineNo = detail.lineNo,
                        rfid = detail.rfid,
                        itemCode = detail.itemCode,
                        description = detail.description,
                        unit = detail.unit,
                        batchNo = detail.batchNo,
                        warehouse = detail.warehouse,
                        location = detail.location
                    )
                }
        )
    }

    /**
     * 人工读取/取消读取选中的明细，读取时间只在首次读取时记录。
     */
    fun toggleRead(lineNos: Set<Int>) {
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

    /**
     * 打开本批次确认抽屉前先停止盘存，避免确认的批次被新读到的标签改变。
     */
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

    /**
     * 提交本批次已读取明细；成功后只标记提交完成，由页面先播放抽屉收起动画再执行后续动作。
     */
    fun submitBatch() {
        val state = _uiState.value
        val order = state.order ?: return
        val rfids = state.readList.map { it.rfid }
        if (rfids.isEmpty() || state.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true, submitError = null) }
        viewModelScope.launch {
            val success = otherPickingRepository.submitBatch(
                OtherPickingConfirmRequest(
                    pickingOrderNo = order.pickingOrderNo,
                    rfids = rfids
                )
            )
            if (success) {
                // 保持抽屉显示，等页面播放完收起动画后调用 finishSubmit。
                _uiState.update {
                    it.copy(isSubmitting = false, submitSucceeded = true, submitError = null)
                }
            } else {
                _uiState.update {
                    it.copy(isSubmitting = false, submitError = "提交失败，请重试")
                }
            }
        }
    }

    /**
     * 确认抽屉收起动画结束后收起抽屉，并把本批次已读取明细从待拣列表移除。
     */
    fun finishSubmit() {
        _uiState.update { current ->
            current.copy(
                showConfirmDrawer = false,
                submitSucceeded = false,
                tools = current.tools.filterNot { it.isRead }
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
     * 停止盘存：只取消任务，读头释放和按钮恢复由控制器完成。
     */
    fun stopRfidScan() {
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
     * 监听东集实体 UHF 侧边键和扳机：按下 RFID 键复用屏幕按钮的 [toggleRfidScan]。
     */
    fun startScanKeyListener() {
        rfidScanController.startScanKeyListener()
    }

    /**
     * 注销实体键监听；监听失败只提示，不影响屏幕按钮的扫描。
     */
    fun stopScanKeyListener() {
        rfidScanController.stopScanKeyListener()
    }

    /**
     * 只标记当前单据里未读且 RFID 匹配的明细，并记录读取时间；确认抽屉打开或提交中忽略新标签。
     */
    private fun markScannedRfid(rfid: String): Boolean {
        val state = _uiState.value
        if (state.showConfirmDrawer || state.isSubmitting) return false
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

    /**
     * ToastNotification 自动消失后清除消息，并递增 id 以便下一次通知重新计时。
     */
    fun onNotificationDismiss() {
        _uiState.update {
            it.copy(notificationMessage = null, notificationId = it.notificationId + 1)
        }
    }

    private fun now(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
}
