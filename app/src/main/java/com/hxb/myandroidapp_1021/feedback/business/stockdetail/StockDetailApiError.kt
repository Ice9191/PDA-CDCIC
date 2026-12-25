package com.hxb.myandroidapp_1021.feedback.business.stockdetail

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class StockDetailApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    STOCK_LIST_DATA_NULL("STOCKDETAIL-API-001", "库存明细列表响应 data 为空"),
    INVALID_QUALITY_RESULT("STOCKDETAIL-API-002", "好坏件变更回执为空或 RFID、好坏件状态与请求不符"),
    QUALITY_RESULT_NULL("STOCKDETAIL-API-003", "好坏件变更校验后返回的 data 为空")
}
