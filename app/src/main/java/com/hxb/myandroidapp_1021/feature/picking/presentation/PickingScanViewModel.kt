package com.hxb.myandroidapp_1021.feature.picking.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.rfid.RfidScanSound
import com.hxb.myandroidapp_1021.core.rfid.RfidScanner
import com.hxb.myandroidapp_1021.core.rfid.ScanInput
import com.hxb.myandroidapp_1021.feature.picking.domain.model.PickingConfirmRequest
import com.hxb.myandroidapp_1021.feature.picking.domain.model.PickingDetail
import com.hxb.myandroidapp_1021.feature.picking.domain.model.PickingDetailStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.model.PickingOrder
import com.hxb.myandroidapp_1021.feature.picking.domain.repository.PickingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

    // 同一时间只保留一笔盘存任务，旧任务清理完成前不会启动新任务
    private var scanJob: Job? = null

    // 提示音请求队列随页面 resumed 生命周期创建，盘存任务只负责入队
    private var soundRequests: Channel<Unit>? = null
    private var soundJob: Job? = null

    // 实体侧边键/扳机监听任务，只在扫描内容显示且页面 resumed 时注册
    private var scanKeyJob: Job? = null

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
        if (_uiState.value.isScanning) stopRfidScan() else startRfidScan()
    }

    /**
     * 启动盘存：加载、确认、提交中或上一笔尚未清理完成时不启动，保证同一时间只有一笔。
     * isScanning 在启动时同步置 true，只在任务 finally 清理完成后恢复；读签通知不再驱动按钮。
     * 读到的 EPC 只映射成业务 RFID 并标记当前单据的未读明细，不改明细业务状态、不提交。
     */
    private fun startRfidScan() {
        val state = _uiState.value
        if (state.isLoading || state.showConfirmDrawer || state.isSubmitting) return
        if (scanJob?.isActive == true) return
        _uiState.update { it.copy(isScanning = true) }
        // UNDISPATCHED：任务创建后立即进入 try，即使马上被取消也一定会执行 finally 清理
        scanJob = viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                rfidScanner.scanEpcs { }.collect { epc ->
                    val rfid = pickingRepository.findRfidByEpc(epc) ?: return@collect
                    // 只有真正把明细改成已读时才排队播放一次提示音
                    if (markScannedRfid(rfid)) soundRequests?.trySend(Unit)
                }
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                showNotification(failure.message ?: "RFID 扫描失败")
            } finally {
                // 取消后仍要释放读头；释放结束前保持 isScanning=true，旧任务结束前无法再启动
                withContext(NonCancellable) {
                    runCatching { rfidScanner.releaseReader() }
                }
                _uiState.update { it.copy(isScanning = false) }
            }
        }
    }

    /**
     * 停止盘存：只取消任务，读头释放和按钮恢复由任务自己的 finally 完成。
     */
    fun stopRfidScan() {
        scanJob?.cancel()
    }

    /**
     * 扫描页恢复时启动提示音队列并在首次播放前预加载，第一声不必等播放器初始化。
     * 队列与盘存异步，单独停止扫描不会丢掉已入队的成功提示。
     */
    fun startScanSound() {
        if (soundJob?.isActive == true) return
        val requests = Channel<Unit>(Channel.UNLIMITED)
        soundRequests = requests
        soundJob = viewModelScope.launch { rfidScanSound.playQueued(requests) }
    }

    /**
     * 扫描页暂停或销毁时释放提示音队列与播放器。
     */
    fun stopScanSound() {
        soundJob?.cancel()
        soundJob = null
        soundRequests = null
    }

    /**
     * 监听东集实体 UHF 侧边键和扳机：每次按下 RFID 键都复用屏幕按钮的 [toggleRfidScan]，
     * 与按钮共享同一个 scanJob/isScanning，不建立第二条盘存流程；条码键不触发盘存。
     * 长按去重由 RfidScannerImpl 完成，取消后由 callbackFlow 解绑实体键回调。
     */
    fun startScanKeyListener() {
        val previousListener = scanKeyJob
        if (previousListener?.isActive == true) return
        scanKeyJob = viewModelScope.launch {
            previousListener?.join()
            try {
                rfidScanner.scanKeyInput().collect { input ->
                    if (input == ScanInput.RFID) toggleRfidScan()
                }
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                showNotification(failure.message ?: "无法连接实体扫描键")
            }
        }
    }

    /**
     * 注销实体键监听；监听失败只提示，不影响屏幕按钮的扫描。
     */
    fun stopScanKeyListener() {
        scanKeyJob?.cancel()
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
