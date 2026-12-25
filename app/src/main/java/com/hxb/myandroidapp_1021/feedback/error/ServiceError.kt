package com.hxb.myandroidapp_1021.feedback.error

interface ServiceError {
    val code: String
    val reason: String
    val userMessage: String
}
