package com.hxb.myandroidapp_1021.feedback.other

import com.hxb.myandroidapp_1021.feedback.error.ApiError
import com.hxb.myandroidapp_1021.feedback.error.NetworkError
import com.hxb.myandroidapp_1021.feedback.error.RfidError
import com.hxb.myandroidapp_1021.feedback.error.ScannerError
import com.hxb.myandroidapp_1021.feedback.error.ServiceError
import com.hxb.myandroidapp_1021.feedback.error.SessionError
import com.hxb.myandroidapp_1021.feedback.error.StorageError

fun formatNetworkMessage(
    error: NetworkError,
    apiId: String? = null,
    message: String = error.userMessage,
    apiError: ApiError? = null,
    sourceCode: String? = null
): String {
    val code = when {
        apiError != null -> apiError.code
        !sourceCode.isNullOrBlank() -> sourceCode
        apiId.isNullOrBlank() -> error.code
        else -> "$apiId / ${error.code}"
    }
    return "$message\n[$code]"
}

fun formatServiceMessage(error: ServiceError): String =
    "${error.userMessage}\n[${error.code}]"

fun formatRfidMessage(error: RfidError): String =
    "${error.userMessage}\n[${error.code}]"

fun formatScannerMessage(error: ScannerError): String =
    "${error.userMessage}\n[${error.code}]"

fun formatSessionMessage(error: SessionError): String =
    "${error.userMessage}\n[${error.code}]"

fun formatStorageMessage(error: StorageError): String =
    "${error.userMessage}\n[${error.code}]"
