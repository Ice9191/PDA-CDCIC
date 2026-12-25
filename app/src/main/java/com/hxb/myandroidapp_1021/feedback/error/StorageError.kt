package com.hxb.myandroidapp_1021.feedback.error

enum class StorageError(
    val code: String,
    val reason: String,
    val userMessage: String
) {
    SESSION_READ_FAILED("STORAGE-ERR-001", "读取本地登录会话失败", NetworkError.SESSION_STORAGE_FAILURE.userMessage),
    SESSION_WRITE_FAILED("STORAGE-ERR-002", "写入本地登录会话失败", NetworkError.SESSION_STORAGE_FAILURE.userMessage),
    SCAN_CONFIG_READ_FAILED("STORAGE-ERR-003", "读取扫描配置失败", "读取配置失败，请重新进入页面"),
    SCAN_CONFIG_WRITE_FAILED("STORAGE-ERR-004", "保存扫描配置失败", "保存配置失败，请重试")
}
