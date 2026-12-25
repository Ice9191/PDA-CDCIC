package com.hxb.myandroidapp_1021.core.rfid

import com.hxb.myandroidapp_1021.core.rfid.enums.ScanInput
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigReadMode
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.MScanConfig
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigSession
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigTarget
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import com.hxb.myandroidapp_1021.feedback.error.RfidError
import com.hxb.myandroidapp_1021.feedback.other.RfidException
import com.seuic.uhf.UHFService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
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

private val TAG_POLL_INTERVAL = 100.milliseconds

@Singleton
class RfidScannerImpl @Inject constructor(
    private val scanConfigRepository: ScanConfigRepository
) : RfidScanner {
    private val readerDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    private val sessionMutex = Mutex()
    private var preparedReader: UHFService? = null

    override suspend fun prepareReader() {
        withContext(readerDispatcher) {
            sessionMutex.withLock { openReader() }
        }
    }

    override suspend fun releaseReader() {
        withContext(readerDispatcher) {
            sessionMutex.withLock { closeReader() }
        }
    }

    override fun scanKeyInput(): Flow<ScanInput> = RfidScanKeyListener.scanKeyInput()

    override suspend fun scanEpcs(
        onMatch: suspend (String) -> Boolean,
        onInventoryChanged: (Boolean) -> Unit
    ) {
        sessionMutex.withLock {
            // 每次开始扫描时读取最新配置，本次扫描期间保持不变
            val config = scanConfigRepository.loadConfig()

            when (config.readMode) {
                EScanConfigReadMode.SINGLE -> scanSingle(config, onMatch, onInventoryChanged)
                EScanConfigReadMode.CONTINUOUS -> scanContinuously(
                    config,
                    onMatch,
                    onInventoryChanged
                )
            }
        }
    }

    // 单次扫描只在业务匹配成功后提前结束，未匹配的标签不影响计时
    private suspend fun scanSingle(
        config: MScanConfig,
        onMatch: suspend (String) -> Boolean,
        onInventoryChanged: (Boolean) -> Unit
    ): Unit = coroutineScope {
        // 盘点成功启动后开始计时，超时后取消本次扫描
        val timeoutJob = launch(start = CoroutineStart.LAZY) {
            delay(config.singleReadTimeoutMs.milliseconds)
            throw RfidException(RfidError.SCAN_TIMEOUT)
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

    // 限时结束时只取消盘存子任务，调用方正常返回
    private suspend fun scanContinuously(
        config: MScanConfig,
        onMatch: suspend (String) -> Boolean,
        onInventoryChanged: (Boolean) -> Unit
    ): Unit = coroutineScope {
        launch {
            val inventoryJob = coroutineContext.job
            val durationMs = config.durationMs

            inventoryEpcs(config) { active ->
                if (active && durationMs != null) {
                    launch {
                        delay(durationMs.milliseconds)
                        inventoryJob.cancel()
                    }
                }
                onInventoryChanged(active)
            }.collect { epc ->
                onMatch(epc)
            }
        }
    }

    private fun inventoryEpcs(
        config: MScanConfig,
        onInventoryChanged: (Boolean) -> Unit
    ): Flow<String> = flow {
        val reader = openReader()
        try {
            configureReader(reader, config)
            currentCoroutineContext().ensureActive()
            if (!reader.inventoryStart()) throw RfidException(RfidError.START_INVENTORY_FAILED)
            try {
                currentCoroutineContext().ensureActive()
                onInventoryChanged(true)
                readUniqueEpcs(reader) { epc -> emit(epc) }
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
    }.flowOn(readerDispatcher)

    // 每轮盘存单独去重，同一个 EPC 仅交给业务层一次
    private suspend fun readUniqueEpcs(
        reader: UHFService,
        emitEpc: suspend (String) -> Unit
    ) {
        val seenEpcs = mutableSetOf<String>()
        while (true) {
            for (tag in reader.tagIDs.orEmpty()) {
                val epc = tag?.getId()?.trim()?.uppercase().orEmpty()
                if (epc.isEmpty() || !seenEpcs.add(epc)) continue
                emitEpc(epc)
            }
            delay(TAG_POLL_INTERVAL)
        }
    }

    private fun configureReader(
        reader: UHFService,
        config: MScanConfig
    ) {
        configurePower(reader, config.power)
        configureInventoryParameters(reader, config.session, config.target)
        if (!reader.setParameters(UHFService.PARAMETER_CLEAR_EPCLIST, 1)) {
            throw RfidException(RfidError.CLEAR_EPC_LIST_FAILED)
        }
    }

    private fun configurePower(
        reader: UHFService,
        power: Int
    ) {
        if (!reader.setPower(power)) {
            throw RfidException(RfidError.SET_POWER_FAILED)
        }
    }

    private fun configureInventoryParameters(
        reader: UHFService,
        session: EScanConfigSession,
        target: EScanConfigTarget
    ) {
        val sessionValue = when (session) {
            EScanConfigSession.S0 -> 0
            EScanConfigSession.S1 -> 1
            EScanConfigSession.S2 -> 2
            EScanConfigSession.S3 -> 3
        }
        if (!reader.setParameters(UHFService.PARAMETER_INVENTORY_SESSION, sessionValue)) {
            throw RfidException(RfidError.SET_SESSION_FAILED)
        }
        val targetValue = when (target) {
            EScanConfigTarget.A -> 0
            EScanConfigTarget.B -> 1
        }
        if (!reader.setParameters(UHFService.PARAMETER_INVENTORY_SESSION_TARGET, targetValue)) {
            throw RfidException(RfidError.SET_TARGET_FAILED)
        }
    }

    private fun openReader(): UHFService {
        preparedReader?.let { return it }
        val reader = try {
            UHFService.getInstance()
        } catch (failure: LinkageError) {
            throw RfidException(RfidError.SDK_UNSUPPORTED, failure)
        }
        if (!reader.open()) throw RfidException(RfidError.OPEN_READER_FAILED)
        preparedReader = reader
        return reader
    }

    private fun closeReader() {
        val reader = preparedReader ?: return
        preparedReader = null
        // 忽略释放异常，避免覆盖主扫描错误并确保状态复位
        runCatching { reader.close() }
    }
}
