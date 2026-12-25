package com.hxb.myandroidapp_1021.feedback.error

enum class ScannerError(
    val code: String,
    val reason: String,
    val userMessage: String
) {
    SDK_UNSUPPORTED(
        "SCANNER-ERR-001",
        "当前设备不支持东集光学扫码 SDK",
        "当前设备不支持东集光学扫码 SDK"
    ),
    OPEN_FAILED("SCANNER-ERR-002", "无法打开光学扫码头", "无法打开光学扫码头"),
    SCAN_FAILED("SCANNER-ERR-003", "光学扫码失败", "光学扫码失败")
}
