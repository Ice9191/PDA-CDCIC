package com.hxb.myandroidapp_1021.core.rfid

import com.hxb.myandroidapp_1021.core.rfid.enums.ScanInput
import com.hxb.myandroidapp_1021.feedback.error.RfidError
import com.hxb.myandroidapp_1021.feedback.other.RfidException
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
            throw RfidException(RfidError.KEY_SDK_UNSUPPORTED, failure)
        }
        val heldKeys = mutableSetOf<Int>()

        // 判断是否仍有 RFID 实体按键处于按下状态
        fun isRfidKeyHeld(): Boolean {
            return RFID_KEY_CODE in heldKeys || TRIGGER_KEY_CODE in heldKeys
        }

        val callback = object : IKeyEventCallback.Stub() {
            override fun onKeyDown(
                keyCode: Int
            ) {
                if (keyCode !in SCAN_KEY_CODES) return
                synchronized(heldKeys) {
                    val wasRfidHeld = isRfidKeyHeld()
                    if (!heldKeys.add(keyCode)) return
                    if (keyCode == BARCODE_KEY_CODE) {
                        trySend(ScanInput.BARCODE)
                    } else if (!wasRfidHeld) {
                        trySend(ScanInput.RFID)
                    }
                }
            }

            override fun onKeyUp(
                keyCode: Int
            ) {
                synchronized(heldKeys) {
                    if (!heldKeys.remove(keyCode)) return
                    if (keyCode != BARCODE_KEY_CODE && !isRfidKeyHeld()) {
                        trySend(ScanInput.RFID_UP)
                    }
                }
            }
        }
        try {
            keys.registerCallback(callback, SCAN_KEY_CODES.joinToString(","))
            awaitClose()
        } finally {
            // 忽略注销异常，避免覆盖监听期间的主错误
            runCatching { keys.unregisterCallback(callback) }
        }
    }.flowOn(Dispatchers.IO)
}
