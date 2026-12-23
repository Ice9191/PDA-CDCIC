package com.hxb.myandroidapp_1021.core.rfid

import android.util.Log
import com.hxb.myandroidapp_1021.core.rfid.enums.ScanInput
import com.seuic.scankey.IKeyEventCallback
import com.seuic.scankey.ScanKeyService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn

private const val RFID_KEY_CODE = 248
private const val BARCODE_KEY_CODE = 249
private const val TRIGGER_KEY_CODE = 250
private val SCAN_KEY_CODES = setOf(RFID_KEY_CODE, BARCODE_KEY_CODE, TRIGGER_KEY_CODE)

object RfidScanKeyListener {
    fun scanKeyInput(): Flow<ScanInput> = callbackFlow {
        val keys = try {
            ScanKeyService.getInstance()
        } catch (failure: LinkageError) {
            throw IllegalStateException("当前设备不支持东集实体扫描键", failure)
        }
        val heldKeys = mutableSetOf<Int>()
        val callback = object : IKeyEventCallback.Stub() {
            override fun onKeyDown(
                keyCode: Int
            ) {
                if (keyCode !in SCAN_KEY_CODES) return
                synchronized(heldKeys) {
                    if (!heldKeys.add(keyCode)) return
                    trySend(if (keyCode == BARCODE_KEY_CODE) ScanInput.BARCODE else ScanInput.RFID)
                }
            }

            override fun onKeyUp(
                keyCode: Int
            ) {
                synchronized(heldKeys) {
                    if (!heldKeys.remove(keyCode)) return
                    if (keyCode == RFID_KEY_CODE || keyCode == TRIGGER_KEY_CODE) {
                        trySend(ScanInput.RFID_UP)
                    }
                }
            }
        }
        try {
            keys.registerCallback(callback, SCAN_KEY_CODES.joinToString(","))
            awaitClose()
        } finally {
            runCatching { keys.unregisterCallback(callback) }
                .onFailure { Log.w("RfidScanner", "注销实体扫描键失败", it) }
        }
    }.flowOn(Dispatchers.IO)
}
