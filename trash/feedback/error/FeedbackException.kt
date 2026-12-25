package com.hxb.myandroidapp_1021.feedback.error

import com.hxb.myandroidapp_1021.feedback.message.NetworkMessage

sealed class FeedbackException(
    val userMessage: String,
    cause: Throwable? = null
) : Exception(userMessage, cause) {
    open class Network(
        val type: NetworkMessage,
        serverMessage: String? = null,
        cause: Throwable? = null
    ) : FeedbackException(serverMessage?.takeUnless(String::isBlank) ?: type.userMessage, cause)

    class Http(val statusCode: Int, serverMessage: String?) :
        Network(NetworkMessage.fromStatusCode(statusCode), serverMessage)

    class Business(val code: Int, serverMessage: String?) :
        Network(NetworkMessage.fromBusinessCode(code), serverMessage)
}
