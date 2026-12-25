package com.hxb.myandroidapp_1021.feedback.business.returns

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class ReturnApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    ORDER_LIST_DATA_NULL("RETURNS-API-001", "归还列表响应 data 为空"),
    ORDER_DETAIL_DATA_NULL("RETURNS-API-002", "归还详情响应 data 为空"),
    ORDER_NO_MISMATCH("RETURNS-API-003", "归还详情单号与请求不一致"),
    CONFIRM_DATA_NULL("RETURNS-API-004", "归还确认响应 data 为空"),
    INVALID_CONFIRM_RESULT("RETURNS-API-005", "归还确认回执单号不符或未确认所提交的明细"),
    INVALID_ORDER_DETAILS("RETURNS-API-006", "归还单号或明细 RFID 为空、行号或 RFID 重复，或明细单号不符"),
    INVALID_ORDER_STATUS("RETURNS-API-007", "无法识别归还单状态"),
    INVALID_DETAIL_STATUS("RETURNS-API-008", "无法识别归还明细状态")
}
