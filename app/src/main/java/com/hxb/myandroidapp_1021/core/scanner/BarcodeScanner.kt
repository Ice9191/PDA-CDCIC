package com.hxb.myandroidapp_1021.core.scanner

import android.content.Context
import com.hxb.myandroidapp_1021.feedback.error.ScannerError
import com.hxb.myandroidapp_1021.feedback.other.ScannerException
import com.seuic.scanner.Scanner
import com.seuic.scanner.Scanner.Status
import com.seuic.scanner.ScannerFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val SCAN_TIMEOUT = 5.seconds

class BarcodeScanner @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    /**
     * 返回首个非空条码，超时或设备取消扫码时返回 null
     */
    suspend fun scan(
        onStarted: () -> Unit = {}
    ): String? = withTimeoutOrNull(SCAN_TIMEOUT) {
        callbackFlow {
            val scanner = openScanner()
            try {
                scanner.setDecodeInfoCallBack { result ->
                    val code = result?.barcode?.trim().orEmpty()
                    if (code.isNotEmpty()) trySend(code)
                }

                scanner.setStatusCallBack { status, _ ->
                    when (status) {
                        Status.STATUS_DECODE_TIMEOUT,
                        Status.STATUS_DECODE_CANCELED -> channel.close()

                        Status.STATUS_ERROR -> channel.close(ScannerException(ScannerError.SCAN_FAILED))
                    }
                }

                scanner.startScan()
                onStarted()
                awaitClose()
            } finally {
                stopScanner(scanner)
            }
        }.firstOrNull()
    }

    private fun openScanner(): Scanner {
        val scanner = try {
            ScannerFactory.getScanner(context, false)
        } catch (failure: LinkageError) {
            throw ScannerException(ScannerError.SDK_UNSUPPORTED, failure)
        }
        if (!scanner.open()) throw ScannerException(ScannerError.OPEN_FAILED)
        return scanner
    }

    // 停止扫码失败时仍需注销本次扫码的回调
    private fun stopScanner(
        scanner: Scanner
    ) {
        try {
            scanner.stopScan()
        } finally {
            scanner.setDecodeInfoCallBack(null)
            scanner.setStatusCallBack(null)
        }
    }
}
