package com.hxb.myandroidapp_1021.feedback.business.tempborrow

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class TempBorrowApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    ORDER_LIST_DATA_NULL("TEMPBORROW-API-001", "临时借用列表响应 data 为空"),
    ORDER_DETAIL_DATA_NULL("TEMPBORROW-API-002", "临时借用详情响应 data 为空"),
    ORDER_NO_MISMATCH("TEMPBORROW-API-003", "临时借用详情单号与请求不一致"),
    OPTIONS_DATA_NULL("TEMPBORROW-API-004", "临时借用候选数据为空"),
    INVALID_INVENTORY_RFID("TEMPBORROW-API-005", "候选库存 RFID 为空或重复"),
    CREATE_DATA_NULL("TEMPBORROW-API-006", "创建临时借用单响应 data 为空"),
    INVALID_CREATE_RESULT("TEMPBORROW-API-007", "新建借用单号为空或明细 RFID 集合与请求不符"),
    CONFIRM_DATA_NULL("TEMPBORROW-API-008", "临时借用确认响应 data 为空"),
    INVALID_CONFIRM_RESULT("TEMPBORROW-API-009", "临时借用确认回执单号不符或未确认所提交的明细"),
    INVALID_ORDER_DETAILS("TEMPBORROW-API-010", "临时借用单号或明细 RFID 为空、行号或 RFID 重复，或明细单号不符"),
    INVALID_ORDER_STATUS("TEMPBORROW-API-011", "无法识别临时借用单状态"),
    INVALID_DETAIL_STATUS("TEMPBORROW-API-012", "无法识别临时借用明细状态")
}
