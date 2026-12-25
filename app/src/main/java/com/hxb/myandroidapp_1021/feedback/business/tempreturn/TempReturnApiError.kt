package com.hxb.myandroidapp_1021.feedback.business.tempreturn

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class TempReturnApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    ORDER_LIST_DATA_NULL("TEMPRETURN-API-001", "临时归还列表响应 data 为空"),
    ORDER_DETAIL_DATA_NULL("TEMPRETURN-API-002", "临时归还详情响应 data 为空"),
    ORDER_NO_MISMATCH("TEMPRETURN-API-003", "临时归还详情单号与请求不一致"),
    CONFIRM_DATA_NULL("TEMPRETURN-API-004", "临时归还确认响应 data 为空"),
    INVALID_CONFIRM_RESULT("TEMPRETURN-API-005", "临时归还确认回执单号不符或未确认所提交的明细"),
    INVALID_ORDER_DETAILS("TEMPRETURN-API-006", "临时归还单号或明细 RFID 为空、行号或 RFID 重复，或明细单号不符"),
    INVALID_ORDER_STATUS("TEMPRETURN-API-007", "无法识别临时归还单状态"),
    INVALID_DETAIL_STATUS("TEMPRETURN-API-008", "无法识别临时归还明细状态")
}
