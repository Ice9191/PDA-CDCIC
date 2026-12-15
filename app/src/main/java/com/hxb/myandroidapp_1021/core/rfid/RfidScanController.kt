package com.hxb.myandroidapp_1021.core.rfid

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
 * 通用 RFID 扫描控制器：统一管理盘存会话、提示音队列、实体扫描键监听及与光学扫码的互斥。
 */
class RfidScanController(
    private val scope: CoroutineScope,
    private val rfidScanner: RfidScanner,
    private val rfidScanSound: RfidScanSound,
    private val findRfidByEpc: suspend (String) -> String?,
    private val onRfidMatched: (String) -> Boolean,
    private val canStartRfidScan: () -> Boolean,
    private val onScanningChanged: (Boolean) -> Unit,
    private val onError: (String) -> Unit
) {
    // 同一时间只保留一笔盘存任务，旧任务清理完成前不会启动新任务
    private var scanJob: Job? = null

    // 互斥的光学扫码任务；取消中的任务仍算未清理，不与盘存或下一次扫码重叠
    private var barcodeJob: Job? = null

    // 提示音请求队列随页面 resumed 生命周期创建，盘存任务只负责入队
    private var soundRequests: Channel<Unit>? = null
    private var soundJob: Job? = null

    // 实体侧边键/扳机监听任务，只在扫描内容显示且页面 resumed 时注册
    private var scanKeyJob: Job? = null

    /**
     * 空闲时启动盘存，盘存中再次触发则停止。
     */
    fun toggleRfidScan() {
        if (scanJob?.isCompleted == false) stopScan() else startRfidScan()
    }

    /**
     * 根据 EPC 匹配业务明细，仅在成功更新为已读取时播放提示音并返回 true。
     */
    private suspend fun matchRfid(epc: String): Boolean {
        val rfid = findRfidByEpc(epc) ?: return false
        if (!onRfidMatched(rfid)) return false
        soundRequests?.trySend(Unit)
        return true
    }

    /**
     * 启动盘存：外部前置条件不满足或上一笔盘存/光学扫码尚未清理完成时不启动。
     */
    private fun startRfidScan() {
        if (!canStartRfidScan()) return
        if (scanJob?.isCompleted == false || barcodeJob?.isCompleted == false) return
        onScanningChanged(true)
        // UNDISPATCHED：任务创建后立即进入 try，即使马上被取消也一定会执行 finally 清理
        scanJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                rfidScanner.scanEpcs(onMatch = ::matchRfid)
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                onError(failure.message ?: "RFID 扫描失败")
            } finally {
                // 取消后仍要释放读头；释放结束前保持扫描中状态，旧任务结束前无法再启动
                withContext(NonCancellable) {
                    runCatching { rfidScanner.releaseReader() }
                }
                onScanningChanged(false)
            }
        }
    }

    /**
     * 停止盘存与互斥的光学扫码任务，读头释放和状态恢复由各任务自己的 finally 完成。
     */
    fun stopScan() {
        scanJob?.cancel()
        barcodeJob?.cancel()
    }

    /**
     * 启动与盘存互斥的光学扫码任务；上一笔扫码未结束时不重复启动，内部可通过回调等待盘存释放读头。
     */
    fun launchBarcodeScan(block: suspend (awaitRfidReleased: suspend () -> Unit) -> Unit) {
        if (barcodeJob?.isCompleted == false) return
        barcodeJob = scope.launch {
            block { scanJob?.cancelAndJoin() }
        }
    }

    /**
     * 扫描页恢复时启动提示音队列并在首次播放前预加载，第一声不必等播放器初始化。
     */
    fun startScanSound() {
        if (soundJob?.isActive == true) return
        val requests = Channel<Unit>(Channel.UNLIMITED)
        soundRequests = requests
        soundJob = scope.launch { rfidScanSound.playQueued(requests) }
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
     * 监听东集实体扫描键；默认按 RFID 键切换盘存，业务方可按页面状态自定义按键分流。
     */
    fun startScanKeyListener(
        onInput: (ScanInput) -> Unit = { input ->
            if (input == ScanInput.RFID) toggleRfidScan()
        }
    ) {
        val previousListener = scanKeyJob
        if (previousListener?.isActive == true) return
        scanKeyJob = scope.launch {
            previousListener?.join()
            try {
                rfidScanner.scanKeyInput().collect { input ->
                    onInput(input)
                }
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                onError(failure.message ?: "无法连接实体扫描键")
            }
        }
    }

    /**
     * 注销实体键监听；监听失败只提示，不影响屏幕按钮的扫描。
     */
    fun stopScanKeyListener() {
        scanKeyJob?.cancel()
    }
}
