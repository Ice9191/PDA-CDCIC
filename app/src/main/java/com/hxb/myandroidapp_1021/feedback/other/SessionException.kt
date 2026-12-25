package com.hxb.myandroidapp_1021.feedback.other

import com.hxb.myandroidapp_1021.feedback.error.SessionError

class SessionException(
    val error: SessionError,
    cause: Throwable? = null
) : Exception(error.reason, cause) {
    val userMessage: String
        get() = formatSessionMessage(error)
}
