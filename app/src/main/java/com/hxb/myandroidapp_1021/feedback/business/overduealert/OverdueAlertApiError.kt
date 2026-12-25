package com.hxb.myandroidapp_1021.feedback.business.overduealert

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class OverdueAlertApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    ALERT_LIST_DATA_NULL("OVERDUEALERT-API-001", "超期告警列表响应 data 为空")
}
