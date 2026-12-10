package com.hxb.myandroidapp_1021.feature.picking.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.rfid.RfidScanController
import com.hxb.myandroidapp_1021.core.rfid.RfidScanSound
import com.hxb.myandroidapp_1021.core.rfid.RfidScanner
import com.hxb.myandroidapp_1021.feature.picking.domain.model.PickingConfirmRequest
import com.hxb.myandroidapp_1021.feature.picking.domain.model.PickingDetail
import com.hxb.myandroidapp_1021.feature.picking.domain.model.PickingDetailStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.model.PickingOrder
import com.hxb.myandroidapp_1021.feature.picking.domain.repository.PickingRepository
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

@HiltViewModel
class PickingScanViewModel @Inject constructor(
    private val pickingRepository: PickingRepository,
    private val rfidScanner: RfidScanner,
    private val rfidScanSound: RfidScanSound
) : ViewModel() {
    private val _uiState = MutableStateFlow(PickingScanUiState(isLoading = true))
    val uiState: StateFlow<PickingScanUiState> = _uiState.asStateFlow()

    // 复用通用 RFID 扫描控制器管理盘存、提示音与实体键监听
    private val rfidScanController = RfidScanController(
        scope = viewModelScope,
        rfidScanner = rfidScanner,
        rfidScanSound = rfidScanSound,
        findRfidByEpc = pickingRepository::findRfidByEpc,
        onRfidMatched = ::markScannedRfid,
        canStartRfidScan = {
            val state = _uiState.value
            !state.isLoading && !state.showConfirmDrawer && !state.isSubmitting
        },
        onScanningChanged = { scanning ->
            _uiState.update { it.copy(isScanning = scanning) }
        },
        onError = ::showNotification
    )

    init {
        loadScanOrder()
    }

    /**
     * 首次加载作业页单据；列表已选定单据时保留列表选择的单据和明细。
     */
    private fun loadScanOrder() {
        viewModelScope.launch {
            val order = pickingRepository.loadScanOrder()
            _uiState.update { state ->
                if (state.order != null) {
                    state.copy(isLoading = false)
                } else {
                    state.copy(isLoading = false, order = order, tools = order.unpickedTools())
                }
            }
        }
    }

    /**
     * 新单据进入同一流程时先停止盘存，再清空上次读签结果，只加载未拣选明细。
     */
    fun selectOrder(order: PickingOrder) {
        stopRfidScan()
        _uiState.update {
            it.copy(isLoading = false, order = order, tools = order.unpickedTools())
        }
    }

    /**
     * 只把未拣选明细转换为本次扫描项，已拣选明细则不进入作业列表。
     */
    private fun PickingOrder.unpickedTools(): List<PickingToolScanItem> =
        details.filter { it.status == PickingDetailStatus.UNPICKED }.map { it.toScanItem() }

    private fun PickingDetail.toScanItem(): PickingToolScanItem = PickingToolScanItem(
        lineNo = lineNo,
        description = description,
        itemCode = itemCode,
        rfid = rfid,
        batchNo = batchNo,
        warehouse = warehouse,
        location = location,
        unit = unit
    )

    /**
     * 本批次确认成功后把对应明细置为已拣选并移除已读器具；单据状态由明细重新汇总。
     */
    private fun confirmPicked() {
        _uiState.update { state ->
            val order = state.order ?: return@update state
            val confirmed = state.tools.filter { it.isRead }
            if (confirmed.isEmpty()) return@update state
            state.copy(
                order = order.markPicked(confirmed.map { it.rfid }.toSet()),
                tools = state.tools.filterNot { it.isRead }
            )
        }
    }

    /**
     * 打开本批次确认抽屉；只改展示状态，不动读签结果，关闭后可继续核对。
     */
    fun openConfirmDrawer() {
        // 打开确认抽屉先停止盘存，确认的批次不再被新标签改变
        stopRfidScan()
        _uiState.update { state ->
            if (state.isSubmitting || state.submitSucceeded || state.readList.isEmpty()) state
            else state.copy(showConfirmDrawer = true, submitSucceeded = false, submitError = null)
        }
    }

    fun dismissConfirmDrawer() {
        _uiState.update { state ->
            if (state.isSubmitting || state.submitSucceeded) state
            else state.copy(showConfirmDrawer = false, submitError = null)
        }
    }

    /**
     * 提交抽屉展示的这一批器具；成功后只标记提交完成，由页面先播放抽屉收起动画再回写明细。
     * TODO: 字段未确定，真实接口接入后以响应结果更新状态和失败原因。
     */
    fun submitBatch() {
        val state = _uiState.value
        val order = state.order ?: return
        val batch = state.readList
        if (state.isSubmitting || batch.isEmpty()) return
        _uiState.update { it.copy(isSubmitting = true, submitError = null) }
        viewModelScope.launch {
            val rfids = batch.map { it.rfid }
            val success = pickingRepository.submitPicking(
                PickingConfirmRequest(orderNo = order.orderNo, rfids = rfids)
            )
            if (!success) {
                _uiState.update { it.copy(isSubmitting = false, submitError = "提交失败，请重试") }
                return@launch
            }
            // 保持抽屉显示，等页面播放完收起动画后调用 completeSubmit。
            _uiState.update {
                it.copy(isSubmitting = false, submitSucceeded = true, submitError = null)
            }
        }
    }

    /**
     * 确认抽屉收起动画结束后收起抽屉，并把本批次已确认的器具从待拣列表移除。
     */
    fun completeSubmit() {
        _uiState.update { it.copy(showConfirmDrawer = false, submitSucceeded = false) }
        confirmPicked()
    }

    /**
     * 只切换本次读签状态及时间，不直接改动明细状态或库存。
     */
    fun toggleRead(ids: Set<Int>) {
        val readDate = now()
        _uiState.update { state ->
            state.copy(tools = state.tools.map { tool ->
                if (tool.lineNo !in ids) tool else tool.copy(
                    isRead = !tool.isRead,
                    readDate = if (tool.isRead) "" else readDate
                )
            })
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
     * 扫描页恢复时启动提示音队列并在首次播放前预加载，第一声不必等播放器初始化。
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
     * 监听东集实体 UHF 侧边键和扳机：每次按下 RFID 键都复用屏幕按钮的 [toggleRfidScan]。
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
     * 只标记当前单据里未读且 RFID 匹配的明细，并记录读取时间；返回是否真的改变了列表。
     * 确认抽屉打开或提交中忽略新标签，保证确认的批次不会在提交中途变化。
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
