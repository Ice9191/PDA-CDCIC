package com.hxb.myandroidapp_1021.core.rfid

import com.hxb.myandroidapp_1021.core.rfid.enums.ScanInput
import kotlinx.coroutines.flow.Flow

interface RfidScanner {
    // 提前打开读头供后续盘存复用
    suspend fun prepareReader()

    // 等待当前盘存结束后关闭读头
    suspend fun releaseReader()

    /**
     * 单次扫描在 onMatch 返回 true 时结束，连续扫描持续处理新 EPC
     */
    suspend fun scanEpcs(
        onMatch: suspend (String) -> Boolean,
        onInventoryChanged: (Boolean) -> Unit = {}
    )

    /**
     * 每次实体键按下时发送对应的读头，松开后才能再次触发同一个键
     */
    fun scanKeyInput(): Flow<ScanInput>
}
