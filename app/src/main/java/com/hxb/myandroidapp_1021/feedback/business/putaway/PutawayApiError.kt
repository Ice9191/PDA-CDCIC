package com.hxb.myandroidapp_1021.feedback.business.putaway

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class PutawayApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    ORDER_LIST_DATA_NULL("PUTAWAY-API-001", "上架列表响应 data 为空"),
    ORDER_DETAIL_DATA_NULL("PUTAWAY-API-002", "上架详情响应 data 为空"),
    INVALID_SUBMIT_RESULT("PUTAWAY-API-003", "上架回执为空、单号或批次行不符，或缺少失败原因"),
    SUBMIT_DATA_NULL("PUTAWAY-API-004", "上架提交校验后返回的 data 为空"),
    INVALID_ORDER_STATUS("PUTAWAY-API-005", "无法识别上架单状态"),
    INVALID_DETAIL_STATUS("PUTAWAY-API-006", "无法识别上架明细状态")
}
