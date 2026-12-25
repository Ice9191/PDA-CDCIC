package com.hxb.myandroidapp_1021.feedback.business.login

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class LoginApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    LOGIN_DATA_NULL("LOGIN-API-001", "登录响应 data 为空"),
    INVALID_CREDENTIALS("LOGIN-API-002", "登录令牌为空、过期时间无效或已过期"),
    LOGIN_RESULT_NULL("LOGIN-API-003", "登录校验后返回的 data 为空")
}
