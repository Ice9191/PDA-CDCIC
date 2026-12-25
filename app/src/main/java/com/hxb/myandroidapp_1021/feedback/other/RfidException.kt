package com.hxb.myandroidapp_1021.feedback.other

import com.hxb.myandroidapp_1021.feedback.error.RfidError

class RfidException(
    val error: RfidError,
    cause: Throwable? = null
) : Exception(error.reason, cause) {
    val userMessage: String
        get() = formatRfidMessage(error)
}
