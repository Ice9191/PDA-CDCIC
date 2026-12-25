package com.hxb.myandroidapp_1021.feedback.other

import com.hxb.myandroidapp_1021.feedback.error.ScannerError

class ScannerException(
    val error: ScannerError,
    cause: Throwable? = null
) : Exception(error.reason, cause) {
    val userMessage: String
        get() = formatScannerMessage(error)
}
