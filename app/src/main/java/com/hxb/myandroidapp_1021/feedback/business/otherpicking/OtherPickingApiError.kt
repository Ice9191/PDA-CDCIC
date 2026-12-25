package com.hxb.myandroidapp_1021.feedback.business.otherpicking

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class OtherPickingApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    ORDER_LIST_DATA_NULL("OTHERPICKING-API-001", "其他拣选列表响应 data 为空"),
    ORDER_DETAIL_DATA_NULL("OTHERPICKING-API-002", "其他拣选详情响应 data 为空"),
    ORDER_NO_MISMATCH("OTHERPICKING-API-003", "其他拣选详情单号与请求不一致"),
    CONFIRM_DATA_NULL("OTHERPICKING-API-004", "其他拣选确认响应 data 为空"),
    INVALID_CONFIRM_RESULT("OTHERPICKING-API-005", "其他拣选确认回执单号不符或未确认所提交的明细"),
    INVALID_ORDER_DETAILS("OTHERPICKING-API-006", "其他拣选单号或明细 RFID 为空、行号或 RFID 重复"),
    INVALID_SOURCE_TYPE("OTHERPICKING-API-007", "无法识别其他拣选来源类型"),
    INVALID_DETAIL_STATUS("OTHERPICKING-API-008", "无法识别其他拣选明细状态")
}
