package com.hxb.myandroidapp_1021.feedback.business.otherputaway

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class OtherPutawayApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    ORDER_LIST_DATA_NULL("OTHERPUTAWAY-API-001", "其他上架列表响应 data 为空"),
    ORDER_DETAIL_DATA_NULL("OTHERPUTAWAY-API-002", "其他上架详情响应 data 为空"),
    ORDER_NO_MISMATCH("OTHERPUTAWAY-API-003", "其他上架详情单号与请求不一致"),
    CONFIRM_DATA_NULL("OTHERPUTAWAY-API-004", "其他上架确认响应 data 为空"),
    INVALID_CONFIRM_RESULT("OTHERPUTAWAY-API-005", "其他上架确认回执单号不符或未确认所提交的明细"),
    INVALID_ORDER_DETAILS("OTHERPUTAWAY-API-006", "其他上架单号或明细 RFID 为空、行号或 RFID 重复"),
    INVALID_SOURCE_TYPE("OTHERPUTAWAY-API-007", "无法识别其他上架来源类型"),
    INVALID_DETAIL_STATUS("OTHERPUTAWAY-API-008", "无法识别其他上架明细状态")
}
