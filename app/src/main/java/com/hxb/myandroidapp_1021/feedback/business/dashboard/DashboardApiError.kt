package com.hxb.myandroidapp_1021.feedback.business.dashboard

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class DashboardApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    USER_DATA_NULL("DASHBOARD-API-001", "工作台用户信息响应 data 为空")
}
