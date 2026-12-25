package com.hxb.myandroidapp_1021.core.network.exception

import com.hxb.myandroidapp_1021.feedback.error.ApiError
import com.hxb.myandroidapp_1021.feedback.error.NetworkError
import com.hxb.myandroidapp_1021.feedback.other.formatNetworkMessage

/**
 * 如何将错误传递给业务层
 */
open class NetworkException(
    val type: NetworkError,
    serverMessage: String? = null,
    cause: Throwable? = null,
    val apiError: ApiError? = null,
    val sourceCode: String? = null
) : Exception(serverMessage?.takeUnless(String::isBlank) ?: type.userMessage, cause) {
    constructor(apiError: ApiError) : this(NetworkError.INVALID_RESPONSE, apiError = apiError)

    var apiId: String? = null
        private set

    fun attachApiId(id: String) {
        if (apiId == null) apiId = id
    }

    val userMessage: String
        get() = formatNetworkMessage(type, apiId, message ?: type.userMessage, apiError, sourceCode)

    fun userMessageWithHint(hint: String): String =
        formatNetworkMessage(
            type,
            apiId,
            "${message ?: type.userMessage}，$hint",
            apiError,
            sourceCode
        )

    class Http(statusCode: Int, serverMessage: String?) :
        NetworkException(NetworkError.fromStatusCode(statusCode), serverMessage)

    class Business(val code: Int, serverMessage: String?) :
        NetworkException(NetworkError.fromBusinessCode(code), serverMessage)
}
