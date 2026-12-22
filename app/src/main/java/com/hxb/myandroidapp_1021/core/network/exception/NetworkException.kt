package com.hxb.myandroidapp_1021.core.network.exception

import com.hxb.myandroidapp_1021.core.network.enums.NetworkError

open class NetworkException(
    val type: NetworkError,
    serverMessage: String? = null,
    cause: Throwable? = null
) : Exception(serverMessage?.takeUnless(String::isBlank) ?: type.userMessage, cause) {
    val userMessage: String
        get() = message ?: type.userMessage

    class Http(statusCode: Int, serverMessage: String?) :
        NetworkException(NetworkError.fromStatusCode(statusCode), serverMessage)

    class Business(val code: Int, serverMessage: String?) :
        NetworkException(NetworkError.fromBusinessCode(code), serverMessage)
}
