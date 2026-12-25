package com.hxb.myandroidapp_1021.feedback.other

import com.hxb.myandroidapp_1021.feedback.error.ServiceError

class ServiceException(val error: ServiceError) : Exception(error.reason) {
    val userMessage: String
        get() = formatServiceMessage(error)
}
