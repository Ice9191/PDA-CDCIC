package com.hxb.myandroidapp_1021.feedback.other

import com.hxb.myandroidapp_1021.feedback.error.ApiError
import com.hxb.myandroidapp_1021.feedback.error.NetworkError
import com.hxb.myandroidapp_1021.feedback.error.ServiceError

fun formatNetworkMessage(
    error: NetworkError,
    apiId: String? = null,
    message: String = error.userMessage,
    apiError: ApiError? = null
): String {
    val code = when {
        apiError != null -> apiError.code
        apiId.isNullOrBlank() -> error.code
        else -> "$apiId / ${error.code}"
    }
    return "$message\n[$code]"
}

fun formatServiceMessage(error: ServiceError): String =
    "${error.userMessage}\n[${error.code}]"
