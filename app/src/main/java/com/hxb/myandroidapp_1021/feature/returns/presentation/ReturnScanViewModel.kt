package com.hxb.myandroidapp_1021.feature.returns.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.rfid.RfidScanSound
import com.hxb.myandroidapp_1021.core.rfid.RfidScanner
import com.hxb.myandroidapp_1021.core.rfid.ScanInput
import com.hxb.myandroidapp_1021.core.scanner.BarcodeScanner
import com.hxb.myandroidapp_1021.feature.returns.domain.model.ReturnBatchConfirmRequest
import com.hxb.myandroidapp_1021.feature.returns.domain.model.ReturnConfirmRequest
import com.hxb.myandroidapp_1021.feature.returns.domain.model.ReturnOrder
import com.hxb.myandroidapp_1021.feature.returns.domain.repository.ReturnRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * 归还上架扫描页：数据来自 ReturnRepository，单条确认成功后同时更新明细和单据进度。
 */
@HiltViewModel
class ReturnScanViewModel @Inject constructor(
    private val returnRepository: ReturnRepository,
    private val rfidScanner: RfidScanner,
    private val barcodeScanner: BarcodeScanner,
    private val rfidScanSound: RfidScanSound
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReturnScanUiState(isLoading = true))
    val uiState: StateFlow<ReturnScanUiState> = _uiState.asStateFlow()

    // 同一时间只保留一笔盘存任务，旧任务清理完成前不会启动新任务
    private var scanJob: Job? = null

    // 确认抽屉的光学扫码任务；取消中的任务仍算未清理，不与下一次条码按键或盘存重叠
    private var barcodeJob: Job? = null

    // 提示音请求队列随页面 resumed 生命周期创建，盘存任务只负责入队
    private var soundRequests: Channel<Unit>? = null
    private var soundJob: Job? = null

    // 实体侧边键/扳机监听任务，只在扫描内容显示且页面 resumed 时注册
    private var scanKeyJob: Job? = null

    // TODO: 字段未确定：登录人信息尚未接入业务模块，暂用模拟上架人，接入后改为当前登录用户。
    private val mockOperator = "张伟"

    init {
        loadScanOrder()
    }

    /**
     * 首次进入加载扫描单据；若列表页已选定单据，则不被模拟响应覆盖。
     */
    private fun loadScanOrder() {
        viewModelScope.launch {
            val order = returnRepository.loadScanOrder()
            _uiState.update { state ->
                if (state.order != null) {
                    state.copy(isLoading = false)
                } else {
                    state.withOrder(order)
                }
            }
        }
    }

    /**
     * 从列表进入扫描页时切换单据，先停止扫描，再按该单据明细重建扫描视图并清空上次读取结果。
     */
    fun selectOrder(order: ReturnOrder) {
        stopScan()
        _uiState.update { it.withOrder(order) }
    }

    /**
     * 点击明细打开单条上架抽屉：仅待上架明细可操作，实际货位不预填，由扫描或输入确定。
     */
    fun selectTool(lineNo: Int) {
        val state = _uiState.value
        if (state.isSubmitting || state.showBatchPutawayDialog) return
        val tool = state.tools.firstOrNull { it.lineNo == lineNo } ?: return
        // 损坏、待送检明细没有系统推荐货位，也不能进入上架抽屉
        if (!tool.canPutaway) return
        // 只对可上架的明细停止盘存，打开抽屉后确认中的明细不再被中途读签改变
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

    /**
     * 打开批量上架弹窗：仅当已读取列表存在可上架明细且空闲时打开，打开前先停止 RFID 盘存。
     */
    fun openBatchPutawayDialog() {
        val state = _uiState.value
        if (state.isLoading || state.isSubmitting || state.showConfirmDrawer || state.readPutawayTools.isEmpty()) {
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
        _uiState.update { it.copy(draftLocation = value) }
    }

    /**
     * 关闭抽屉不提交，丢弃本次未保存的货位调整，保留已读取结果。
     */
    fun dismissConfirmDrawer() {
        // 关闭抽屉即取消未完成的货位码扫码，避免迟到结果写回已关闭的抽屉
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

    /**
     * 关闭批量上架弹窗不提交，丢弃本次货位输入并保留已读取结果。
     */
    fun dismissBatchPutawayDialog() {
        // 关闭弹窗即取消未完成的货位码扫码，避免迟到结果写回已关闭的弹窗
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

    /**
     * 只提交当前选中明细：要求已完成 RFID 核对且实际货位有效，成功后更新该明细与单据进度。
     * TODO: 字段未确定，接入真实接口后以响应结果更新明细、上架人和上架时间。
     */
    fun confirmPutaway(onSuccess: (ReturnOrder) -> Unit) {
        val state = _uiState.value
        val order = state.order ?: return
        val tool = state.selectedTool ?: return
        val location = state.draftLocation.trim()
        if (state.isSubmitting || !tool.canPutaway || location.isBlank()) return
        if (!tool.isRead) {
            _uiState.update { it.copy(submitError = "请先完成该器具的 RFID 核对") }
            return
        }
        submitPutawayLines(
            order = order,
            lineNos = setOf(tool.lineNo),
            location = location,
            successMessage = "上架成功",
            onSuccess = onSuccess
        ) {
            returnRepository.submitPutaway(
                ReturnConfirmRequest(
                    orderNo = order.orderNo,
                    lineNo = tool.lineNo,
                    rfid = tool.rfid,
                    locationCode = location
                )
            )
        }
    }

    /**
     * 批量提交已读取的可上架明细到同一实际货位，成功后同步更新明细与单据进度。
     * TODO: 字段未确定，接入真实接口后以响应结果更新明细、上架人和上架时间。
     */
    fun confirmBatchPutaway(onSuccess: (ReturnOrder) -> Unit) {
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
            successMessage = "已上架 ${targets.size} 件工具",
            onSuccess = onSuccess
        ) {
            returnRepository.submitBatchPutaway(
                ReturnBatchConfirmRequest(
                    orderNo = order.orderNo,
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
        order: ReturnOrder,
        lineNos: Set<Int>,
        location: String,
        successMessage: String,
        onSuccess: (ReturnOrder) -> Unit,
        submitRequest: suspend () -> Boolean
    ) {
        // 开始提交即停止扫码，避免迟到结果改动已提交的货位
        stopScan()
        _uiState.update { it.copy(isSubmitting = true, submitError = null) }
        viewModelScope.launch {
            if (!submitRequest()) {
                _uiState.update {
                    it.copy(isSubmitting = false, submitError = "提交失败，请重试")
                }
                return@launch
            }
            val at = now()
            val updatedOrder = order.markPutaway(lineNos, location, mockOperator, at)
            _uiState.update { current ->
                current.copy(
                    order = updatedOrder,
                    // 上架完成的明细从待上架列表移除，扫描页只保留待上架物资
                    tools = current.tools.filterNot { it.lineNo in lineNos },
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
            onSuccess(updatedOrder)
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

    private fun now(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    /**
     * 只切换本次读签状态及时间，不直接改动单据已完成数量或库存。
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
     * 用未上架明细重建扫描视图；损坏、待送检明细保留展示，便于现场核对，但不能上架。
     */
    private fun ReturnScanUiState.withOrder(order: ReturnOrder): ReturnScanUiState {
        val tools = order.details.filterNot { it.isPutaway }.map { it.toScanItem() }
        return copy(
            isLoading = false,
            order = order,
            tools = tools,
            selectedLineId = null,
            showConfirmDrawer = false,
            showBatchPutawayDialog = false,
            draftLocation = "",
            submitError = null
        )
    }

    /**
     * RFID 按钮：空闲时开始盘存，盘存中再次点击停止。
     */
    fun toggleRfidScan() {
        if (_uiState.value.isScanning) stopScan() else startRfidScan()
    }

    /**
     * 启动盘存：加载、确认、提交中或上一笔扫描（盘存或光学扫码）尚未清理完成时不启动，保证同一时间只有一笔。
     * isScanning 在启动时同步置 true，只在任务 finally 清理完成后恢复；读签通知不再驱动按钮。
     * 读到的 EPC 只映射成业务 RFID 并标记当前单据的未读明细，不改明细业务状态、不提交。
     */
    private fun startRfidScan() {
        val state = _uiState.value
        if (state.isLoading || state.isLocationConfirmOpen || state.isSubmitting) return
        if (scanJob?.isCompleted == false || barcodeJob?.isCompleted == false) return
        _uiState.update { it.copy(isScanning = true) }
        // UNDISPATCHED：任务创建后立即进入 try，即使马上被取消也一定会执行 finally 清理
        scanJob = viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                rfidScanner.scanEpcs { }.collect { epc ->
                    val rfid = returnRepository.findRfidByEpc(epc) ?: return@collect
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
     * 停止扫描：取消盘存和货位码扫码任务，读头释放和按钮恢复由任务自己的 finally 完成。
     */
    fun stopScan() {
        scanJob?.cancel()
        barcodeJob?.cancel()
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
     * 监听东集实体 UHF 侧边键和扳机，按最新抽屉状态分流按键：
     * 列表页 RFID 键复用屏幕按钮的 [toggleRfidScan]，与按钮共享同一个 scanJob/isScanning；
     * 确认抽屉只处理条码键读取实际货位，RFID 键忽略，避免读签改变确认中的明细。
     * 长按去重由 RfidScannerImpl 完成，取消后由 callbackFlow 解绑实体键回调。
     */
    fun startScanKeyListener() {
        val previousListener = scanKeyJob
        if (previousListener?.isActive == true) return
        scanKeyJob = viewModelScope.launch {
            previousListener?.join()
            try {
                rfidScanner.scanKeyInput().collect { input ->
                    if (_uiState.value.isLocationConfirmOpen) {
                        if (input == ScanInput.BARCODE) startDraftLocationScan()
                    } else if (input == ScanInput.RFID) {
                        toggleRfidScan()
                    }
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
     * 确认抽屉或批量弹窗内按条码键：光学扫码读到的任意非空码都直接作为实际货位写入当前表单，
     * 不做码制、格式或货位校验，也不自动上架；货位仍可用键盘人工调整。
     * 打开确认界面时盘存已取消，这里先等它释放读头；光学扫码未清理时连按不再启动，避免抢占同一读头。
     * 结果按启动时的目标界面核对，关闭、切换明细、提交中或页面暂停后到达的结果直接丢弃。
     */
    private fun startDraftLocationScan() {
        val state = _uiState.value
        if (!state.isLocationConfirmOpen || state.isSubmitting) return
        if (barcodeJob?.isCompleted == false) return
        val isDrawerTarget = state.showConfirmDrawer
        val lineNo = if (isDrawerTarget) state.selectedLineId ?: return else null
        barcodeJob = viewModelScope.launch {
            // 整轮扫码（等待盘存释放读头 + 光学解码）都标记为扫描中，取消、超时和异常由 finally 复原
            try {
                _uiState.update { it.copy(isLocationScanning = true) }
                scanJob?.cancelAndJoin()
                val code = try {
                    barcodeScanner.scan {}
                } catch (failure: CancellationException) {
                    throw failure
                } catch (failure: Exception) {
                    // 确认界面已关闭或切换明细时不再提示，避免影响其它页面
                    if (isLocationScanTargetShown(isDrawerTarget, lineNo)) {
                        showNotification(failure.message ?: "货位码扫描失败")
                    }
                    return@launch
                }
                if (!isLocationScanTargetShown(isDrawerTarget, lineNo)) return@launch
                if (code == null) {
                    showNotification("未读到货位码")
                    return@launch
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
            state.showConfirmDrawer && state.selectedLineId == lineNo
        } else {
            state.showBatchPutawayDialog
        }
    }

    /**
     * 只标记当前单据里未读、可上架且 RFID 匹配的明细并记录读取时间；返回是否真的改变了列表。
     * 损坏、待送检明细和确认中/提交中的批次都不改列表，避免确认的明细被中途读签改变。
     */
    private fun markScannedRfid(rfid: String): Boolean {
        val state = _uiState.value
        if (state.isLocationConfirmOpen || state.isSubmitting) return false
        val target = state.tools.firstOrNull { !it.isRead && it.canPutaway && it.rfid == rfid }
            ?: return false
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
}
