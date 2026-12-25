package com.hxb.myandroidapp_1021.feedback.other

import com.hxb.myandroidapp_1021.feedback.error.StorageError

class StorageException(
    val error: StorageError,
    cause: Throwable? = null
) : Exception(error.reason, cause) {
    val userMessage: String
        get() = formatStorageMessage(error)
}
