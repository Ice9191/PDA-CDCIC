package com.hxb.myandroidapp_1021.core.rfid

import android.util.Log
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ReadMode
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ScanConfigModel
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ScanSession
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ScanTarget
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import com.seuic.scankey.IKeyEventCallback
import com.seuic.scankey.ScanKeyService
import com.seuic.uhf.UHFService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class RfidScannerImpl @Inject constructor(
    private val scanConfigRepository: ScanConfigRepository
) : RfidScanner {
    private val dispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    private val sessionMutex = Mutex()
    private var preparedReader: UHFService? = null

    override fun scanKeyInput(): Flow<ScanInput> = callbackFlow {
        val keys = try {
            ScanKeyService.getInstance()
        } catch (failure: LinkageError) {
            throw IllegalStateException("当前设备不支持东集实体扫描键", failure)
        }
        val heldKeys = mutableSetOf<Int>()
        val callback = object : IKeyEventCallback.Stub() {
            override fun onKeyDown(keyCode: Int) {
                if (keyCode !in scanKeyCodes) return
                synchronized(heldKeys) {
                    if (!heldKeys.add(keyCode)) return
                    trySend(if (keyCode == barcodeKeyCode) ScanInput.BARCODE else ScanInput.RFID)
                }
            }

            override fun onKeyUp(keyCode: Int) {
                synchronized(heldKeys) {
                    heldKeys.remove(keyCode)
                }
            }
        }
        try {
            keys.registerCallback(callback, scanKeyCodes.joinToString(","))
            awaitClose()
        } finally {
            runCatching { keys.unregisterCallback(callback) }
                .onFailure { Log.w("RfidScanner", "注销实体扫描键失败", it) }
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun prepareReader() {
        withContext(dispatcher) {
            sessionMutex.withLock { openReader() }
        }
    }

    override suspend fun releaseReader() {
        withContext(dispatcher) {
            sessionMutex.withLock { closeReader() }
        }
    }

    override suspend fun scanEpcs(
        onMatch: suspend (String) -> Boolean,
        onInventoryChanged: (Boolean) -> Unit
    ) {
        sessionMutex.withLock {
            // 每次开始扫描时读取最新配置，本次扫描期间保持不变。
            val config = scanConfigRepository.loadConfig()

            when (config.readMode) {
                ReadMode.SINGLE -> coroutineScope {
                    // 盘点成功启动后开始计时，超时后取消本次扫描
                    val timeoutJob = launch(start = CoroutineStart.LAZY) {
                        delay(config.singleReadTimeoutMs.milliseconds)
                        error("扫描超时")
                    }

                    try {
                        inventoryEpcs(config) { active ->
                            if (active) timeoutJob.start()
                            onInventoryChanged(active)
                        }.firstOrNull { epc ->
                            val matched = onMatch(epc)
                            if (matched) timeoutJob.cancel()
                            matched
                        }
                    } finally {
                        timeoutJob.cancel()
                    }
                }

                ReadMode.CONTINUOUS -> coroutineScope {
                    launch {
                        val inventoryJob = coroutineContext.job

                        inventoryEpcs(config) { active ->
                            // 盘点成功启动后开始计时，不限时则不创建计时任务
                            if (active) {
                                config.durationMs?.let { durationMs ->
                                    launch {
                                        delay(durationMs.milliseconds)
                                        inventoryJob.cancel()
                                    }
                                }
                            }
                            onInventoryChanged(active)
                        }.collect { epc ->
                            onMatch(epc)
                        }
                    }
                }
            }
        }
    }

    /**
     * 应用本次扫描的硬件参数，并清空上一次盘点结果。
     */
    private fun configureReader(
        reader: UHFService,
        config: ScanConfigModel
    ) {
        // 开始扫描前应用本次配置的发射功率
        check(reader.setPower(config.power)) {
            "无法设置 RFID 发射功率为 ${config.power} dBm"
        }
        // 读取设备当前功率
        val actualPower = reader.power
        Log.d("RfidScanner", "配置功率：${config.power} dBm，读头返回功率：${actualPower} dBm")
        // 设置 RFID 盘点会话
        val session = when (config.session) {
            ScanSession.S0 -> 0
            ScanSession.S1 -> 1
            ScanSession.S2 -> 2
            ScanSession.S3 -> 3
        }
        check(reader.setParameters(UHFService.PARAMETER_INVENTORY_SESSION, session)) {
            "无法设置 RFID 会话机制为 ${config.session.name}"
        }
        // 设置 RFID 盘点目标状态
        val target = when (config.target) {
            ScanTarget.A -> 0
            ScanTarget.B -> 1
        }
        check(reader.setParameters(UHFService.PARAMETER_INVENTORY_SESSION_TARGET, target)) {
            "无法设置 RFID 翻转状态为 ${config.target.name}"
        }
        Log.d(
            "RfidScanner",
            "会话机制：${config.session.name}，参数值：$session，翻转状态：${config.target.name}，参数值：$target"
        )
        check(reader.setParameters(UHFService.PARAMETER_CLEAR_EPCLIST, 1)) {
            "无法清空 RFID 读头的上次扫描结果"
        }
    }

    private fun inventoryEpcs(
        config: ScanConfigModel,
        onInventoryChanged: (Boolean) -> Unit
    ): Flow<String> = flow {
        val reader = openReader()
        try {
            configureReader(reader, config)
            currentCoroutineContext().ensureActive()
            check(reader.inventoryStart()) { "无法开始 RFID 扫描" }
            try {
                currentCoroutineContext().ensureActive()
                onInventoryChanged(true)
                val seenEpcs = mutableSetOf<String>()
                while (true) {
                    for (tag in reader.tagIDs.orEmpty()) {
                        val epc = tag?.getId()?.trim()?.uppercase().orEmpty()
                        if (epc.isNotEmpty() && seenEpcs.add(epc)) emit(epc)
                    }
                    delay(100L.milliseconds)
                }
            } finally {
                onInventoryChanged(false)
                reader.inventoryStop()
            }
        } catch (failure: CancellationException) {
            throw failure
        } catch (failure: Exception) {
            closeReader()
            throw failure
        }
    }.flowOn(dispatcher)

    private fun openReader(): UHFService {
        preparedReader?.let { return it }
        val reader = try {
            UHFService.getInstance()
        } catch (failure: LinkageError) {
            throw IllegalStateException("当前设备不支持东集 RFID 扫描", failure)
        }
        check(reader.open()) { "无法打开 RFID 读头" }
        preparedReader = reader
        return reader
    }

    private fun closeReader() {
        val reader = preparedReader ?: return
        preparedReader = null
        runCatching { reader.close() }.onFailure { Log.w("RfidScanner", "关闭 RFID 读头失败", it) }
    }

    private companion object {
        // UTouch 的 UHF 按键为 248，扳机为 250
        const val barcodeKeyCode = 249
        val scanKeyCodes = setOf(248, barcodeKeyCode, 250)
    }
}
