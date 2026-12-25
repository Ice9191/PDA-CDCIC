package com.hxb.myandroidapp_1021.core.rfid

import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.rfid.enums.ScanInput
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import com.hxb.myandroidapp_1021.feedback.error.RfidError
import com.hxb.myandroidapp_1021.feedback.other.RfidException
import com.hxb.myandroidapp_1021.feedback.other.StorageException
import com.hxb.myandroidapp_1021.feedback.other.formatRfidMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 通用 RFID 扫描控制器：统一管理盘存会话、提示音队列、实体扫描键监听及与光学扫码的互斥
 */
class RfidScanController(
    private val scope: CoroutineScope,
    private val rfidScanner: RfidScanner,
    private val rfidScanSound: RfidScanSound,
    private val scanConfigRepository: ScanConfigRepository,
    private val findRfidByEpc: suspend (String) -> String?,
    private val onRfidMatched: (String) -> Boolean,
    private val canStartRfidScan: () -> Boolean,
    private val onScanningChanged: (Boolean) -> Unit,
    private val onError: (String) -> Unit
) {
    private var rfidScanJob: Job? = null
    private var barcodeScanJob: Job? = null

    // 提示音请求队列随页面 resumed 生命周期创建，盘存任务只负责入队
    private var soundRequests: Channel<Unit>? = null
    private var soundPlaybackJob: Job? = null

    // 实体侧边键/扳机监听任务，只在扫描内容显示且页面 resumed 时注册
    private var keyListenerJob: Job? = null

    // 取消中的任务仍占用设备，直到清理结束才能启动下一次扫描
    private val isRfidScanBusy: Boolean
        get() = rfidScanJob?.isCompleted == false

    private val isBarcodeScanBusy: Boolean
        get() = barcodeScanJob?.isCompleted == false

    /**
     * 空闲时启动盘存，盘存中再次触发则停止
     */
    fun toggleRfidScan() {
        if (isRfidScanBusy) stopScan() else startRfidScan()
    }

    /**
     * 停止盘存与互斥的光学扫码任务，读头释放和状态恢复由各任务自己的 finally 完成
     */
    fun stopScan() {
        rfidScanJob?.cancel()
        barcodeScanJob?.cancel()
    }

    /**
     * 启动与盘存互斥的光学扫码任务；上一笔扫码未结束时不重复启动，内部可通过回调等待盘存释放读头
     */
    fun launchBarcodeScan(
        block: suspend (awaitRfidReleased: suspend () -> Unit) -> Unit
    ) {
        if (isBarcodeScanBusy) return
        barcodeScanJob = scope.launch {
            block { rfidScanJob?.cancelAndJoin() }
        }
    }

    /**
     * 扫描页恢复时启动提示音队列并在首次播放前预加载，第一声不必等播放器初始化
     */
    fun startScanSound() {
        if (soundPlaybackJob?.isActive == true) return
        val requests = Channel<Unit>(Channel.UNLIMITED)
        soundRequests = requests
        soundPlaybackJob = scope.launch { rfidScanSound.playQueued(requests) }
    }

    /**
     * 扫描页暂停或销毁时释放提示音队列与播放器
     */
    fun stopScanSound() {
        soundPlaybackJob?.cancel()
        soundPlaybackJob = null
        soundRequests = null
    }

    /**
     * 根据读取配置处理 RFID 实体按键，条码按键由业务页面处理
     */
    fun startScanKeyListener(
        onBarcodeKey: () -> Unit = {}
    ) {
        val previousListener = keyListenerJob
        if (previousListener?.isActive == true) return
        keyListenerJob = scope.launch {
            previousListener?.join()
            var holdScanJob: Job? = null
            try {
                val config = scanConfigRepository.loadConfig()
                rfidScanner.scanKeyInput().collect { input ->
                    when (input) {
                        ScanInput.RFID -> {
                            if (config.isHoldMode) {
                                if (holdScanJob?.isActive != true) {
                                    holdScanJob = startRfidScan()
                                }
                            } else {
                                toggleRfidScan()
                            }
                        }

                        ScanInput.RFID_UP -> {
                            holdScanJob?.cancelAndJoin()
                            holdScanJob = null
                        }

                        ScanInput.BARCODE -> {
                            onBarcodeKey()
                        }
                    }
                }
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: StorageException) {
                onError(failure.userMessage)
            } catch (failure: RfidException) {
                onError(failure.userMessage)
            } catch (_: Exception) {
                onError(formatRfidMessage(RfidError.KEY_LISTENER_FAILED))
            } finally {
                holdScanJob?.cancel()
            }
        }
    }

    /**
     * 注销实体键监听；监听失败只提示，不影响屏幕按钮的扫描
     */
    fun stopScanKeyListener() {
        keyListenerJob?.cancel()
    }

    /**
     * 根据 EPC 匹配业务明细，仅在成功更新为已读取时播放提示音并返回 true
     */
    private suspend fun matchRfid(
        epc: String
    ): Boolean {
        val rfid = findRfidByEpc(epc) ?: return false
        if (!onRfidMatched(rfid)) return false
        soundRequests?.trySend(Unit)
        return true
    }

    /**
     * 启动盘存：外部前置条件不满足或上一笔盘存/光学扫码尚未清理完成时不启动
     */
    private fun startRfidScan(): Job? {
        if (!canStartRfidScan()) return null
        if (isRfidScanBusy || isBarcodeScanBusy) return null
        onScanningChanged(true)
        // UNDISPATCHED：任务创建后立即进入 try，即使马上被取消也一定会执行 finally 清理
        rfidScanJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                rfidScanner.scanEpcs(onMatch = ::matchRfid)
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: NetworkException) {
                onError(failure.userMessage)
            } catch (failure: StorageException) {
                onError(failure.userMessage)
            } catch (failure: RfidException) {
                onError(failure.userMessage)
            } catch (_: Exception) {
                onError(formatRfidMessage(RfidError.SCAN_FAILED))
            } finally {
                releaseReaderSafely()
                onScanningChanged(false)
            }
        }
        return rfidScanJob
    }

    // 即使任务已取消也要等待读头释放，清理完成后才能恢复空闲状态
    private suspend fun releaseReaderSafely() {
        withContext(NonCancellable) {
            runCatching { rfidScanner.releaseReader() }
        }
    }
}
