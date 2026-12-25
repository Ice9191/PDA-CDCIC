package com.hxb.myandroidapp_1021.feedback.error

enum class RfidError(
    val code: String,
    val reason: String,
    val userMessage: String
) {
    SDK_UNSUPPORTED("RFID-ERR-001", "当前设备不支持东集 RFID 扫描", "当前设备不支持东集 RFID 扫描"),
    OPEN_READER_FAILED("RFID-ERR-002", "无法打开 RFID 读头", "无法打开 RFID 读头"),
    START_INVENTORY_FAILED("RFID-ERR-003", "无法开始 RFID 扫描", "无法开始 RFID 扫描"),
    CLEAR_EPC_LIST_FAILED(
        "RFID-ERR-004",
        "无法清空 RFID 读头的上次扫描结果",
        "无法清空 RFID 读头的上次扫描结果"
    ),
    SET_POWER_FAILED("RFID-ERR-005", "无法设置 RFID 发射功率", "无法设置 RFID 发射功率"),
    SET_SESSION_FAILED("RFID-ERR-006", "无法设置 RFID 会话机制", "无法设置 RFID 会话机制"),
    SET_TARGET_FAILED("RFID-ERR-007", "无法设置 RFID 翻转状态", "无法设置 RFID 翻转状态"),
    SCAN_TIMEOUT("RFID-ERR-008", "单次 RFID 扫描超时", "扫描超时"),
    KEY_SDK_UNSUPPORTED(
        "RFID-ERR-009",
        "当前设备不支持东集实体扫描键",
        "当前设备不支持东集实体扫描键"
    ),
    KEY_LISTENER_FAILED("RFID-ERR-010", "连接实体扫描键失败", "无法连接实体扫描键"),
    SCAN_FAILED("RFID-ERR-011", "RFID 扫描失败", "RFID 扫描失败")
}
