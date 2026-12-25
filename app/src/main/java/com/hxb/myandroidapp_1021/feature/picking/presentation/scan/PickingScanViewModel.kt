package com.hxb.myandroidapp_1021.feature.picking.presentation.scan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.rfid.RfidScanController
import com.hxb.myandroidapp_1021.core.rfid.RfidScanSound
import com.hxb.myandroidapp_1021.core.rfid.RfidScanner
import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingDetailStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingDetail
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingOrder
import com.hxb.myandroidapp_1021.feature.picking.domain.repository.PickingRepository
import com.hxb.myandroidapp_1021.feature.picking.domain.usecase.MatchPickingRfidUseCase
import com.hxb.myandroidapp_1021.feature.picking.domain.usecase.SubmitPickingUseCase
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import com.hxb.myandroidapp_1021.feedback.business.picking.PickingScanFeedback
import com.hxb.myandroidapp_1021.navigation.PickingScan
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

@HiltViewModel
class PickingScanViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val matchPickingRfid: MatchPickingRfidUseCase,
    private val pickingRepository: PickingRepository,
    private val submitPickingUseCase: SubmitPickingUseCase,
    private val rfidScanner: RfidScanner,
    private val rfidScanSound: RfidScanSound,
    scanConfigRepository: ScanConfigRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MPickingScanUiState(isLoading = true))
    val uiState: StateFlow<MPickingScanUiState> = _uiState.asStateFlow()

    private val rfidScanController = RfidScanController(
        scope = viewModelScope,
        rfidScanner = rfidScanner,
        rfidScanSound = rfidScanSound,
        scanConfigRepository = scanConfigRepository,
        findRfidByEpc = pickingRepository::findRfidByEpc,
        onRfidMatched = ::markScannedRfid,
        canStartRfidScan = {
            val state = _uiState.value
            state.tools.isNotEmpty() && !state.showConfirmDrawer && !state.isSubmitting
        },
        onScanningChanged = { scanning ->
            _uiState.update { it.copy(isScanning = scanning) }
        },
        onError = ::showNotification
    )

    init {
        val orderNo = savedStateHandle.toRoute<PickingScan>().orderNo
        viewModelScope.launch {
            try {
                val order = pickingRepository.loadScanOrder(orderNo)
                _uiState.update {
                    it.copy(isLoading = false, order = order, tools = order.unpickedTools())
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                _uiState.update { it.copy(isLoading = false) }
                showNotification(error.userMessage)
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false) }
                showNotification(PickingScanFeedback.LOAD_FAILED)
            }
        }
    }

    /**
     * 只把未拣选明细转换为本次扫描项，已拣选明细则不进入作业列表
     */
    private fun MPickingOrder.unpickedTools(): List<MPickingToolScanItem> =
        if (status == EPickingStatus.CLOSED) emptyList()
        else details.filter { it.status == EPickingDetailStatus.UNPICKED }.map { it.toScanItem() }

    private fun MPickingDetail.toScanItem(): MPickingToolScanItem = MPickingToolScanItem(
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
     * 打开本批次确认抽屉；只改展示状态，不动读签结果，关闭后可继续核对
     */
    fun openConfirmDrawer() {
        stopRfidScan()
        _uiState.update { state ->
            if (state.isSubmitting || state.submitSucceeded || state.readList.isEmpty()) state
            else state.copy(showConfirmDrawer = true, submitError = null)
        }
    }

    fun dismissConfirmDrawer() {
        _uiState.update { state ->
            if (state.isSubmitting || state.submitSucceeded) state
            else state.copy(showConfirmDrawer = false, submitError = null)
        }
    }

    /**
     * 提交本批次已核对的工器具，失败时保留扫描结果
     */
    fun submitBatch() {
        val state = _uiState.value
        val order = state.order ?: return
        val batch = state.readList

        if (state.isSubmitting || state.submitSucceeded || batch.isEmpty()) return

        _uiState.update {
            it.copy(
                isSubmitting = true,
                submitError = null
            )
        }

        viewModelScope.launch {
            try {
                val res = submitPickingUseCase(
                    order = order,
                    rfids = batch.map { it.rfid }
                )

                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submittedOrder = res
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: NetworkException) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submitError = e.userMessage
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submitError = PickingScanFeedback.SUBMIT_FAILED
                    )
                }
            }
        }
    }

    /**
     * 确认抽屉收起后应用提交成功的订单，重新生成待拣选列表
     */
    fun completeSubmit() {
        _uiState.update { state ->
            val order = state.submittedOrder ?: return@update state

            state.copy(
                order = order,
                tools = order.unpickedTools(),
                showConfirmDrawer = false,
                submittedOrder = null
            )
        }
    }

    /**
     * 只切换本次读签状态及时间，不直接改动明细状态或库存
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
     * RFID 按钮：空闲时开始盘存，盘存中再次点击停止
     */
    fun toggleRfidScan() {
        rfidScanController.toggleRfidScan()
    }

    /**
     * 停止盘存：只取消任务，读头释放和按钮恢复由控制器完成
     */
    fun stopRfidScan() {
        rfidScanController.stopScan()
    }

    /**
     * 扫描页恢复时启动提示音队列并在首次播放前预加载，第一声不必等播放器初始化
     */
    fun startScanSound() {
        rfidScanController.startScanSound()
    }

    /**
     * 扫描页暂停或销毁时释放提示音队列与播放器
     */
    fun stopScanSound() {
        rfidScanController.stopScanSound()
    }

    /**
     * 监听东集实体 UHF 侧边键和扳机：每次按下 RFID 键都复用屏幕按钮的 toggleRfidScan
     */
    fun startScanKeyListener() {
        rfidScanController.startScanKeyListener()
    }

    /**
     * 注销实体键监听；监听失败只提示，不影响屏幕按钮的扫描
     */
    fun stopScanKeyListener() {
        rfidScanController.stopScanKeyListener()
    }

    /**
     * 只标记当前单据里未读且 RFID 匹配的明细，并记录读取时间；返回是否真的改变了列表
     * 确认抽屉打开或提交中忽略新标签，保证确认的批次不会在提交中途变化
     */
    private fun markScannedRfid(rfid: String): Boolean {
        val state = _uiState.value
        if (state.showConfirmDrawer || state.isSubmitting) return false
        val order = state.order ?: return false
        val lineNo =
            matchPickingRfid(order, rfid, state.readList.mapTo(mutableSetOf()) { it.lineNo })
                ?: return false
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

    /**
     * ToastNotification 自动消失后清除消息，并递增 id 以便下一次通知重新计时
     */
    fun onNotificationDismiss() {
        _uiState.update {
            it.copy(notificationMessage = null, notificationId = it.notificationId + 1)
        }
    }

    private fun now(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
}
