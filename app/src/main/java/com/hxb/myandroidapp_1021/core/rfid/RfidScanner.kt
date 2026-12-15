package com.hxb.myandroidapp_1021.core.rfid

import kotlinx.coroutines.flow.Flow

interface RfidScanner {
    suspend fun prepareReader()

    suspend fun releaseReader()

    /**
     * 采集 EPC 并交由业务层匹配，匹配成功时 onMatch 返回 true。
     */
    suspend fun scanEpcs(
        onMatch: suspend (String) -> Boolean,
        onInventoryChanged: (Boolean) -> Unit = {}
    )

    /**
     * 每次实体键按下时发送对应的读头，松开后才能再次触发同一个键。
     */
    fun scanKeyInput(): Flow<ScanInput>
}

enum class ScanInput {
    RFID,
    BARCODE
}
