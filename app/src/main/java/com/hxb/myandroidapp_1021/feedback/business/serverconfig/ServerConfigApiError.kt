package com.hxb.myandroidapp_1021.feedback.business.serverconfig

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class ServerConfigApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    HEALTH_DATA_NULL("SERVERCONFIG-API-001", "服务器健康检查响应 data 为空"),
    HEALTH_UNAVAILABLE("SERVERCONFIG-API-002", "服务器健康检查返回不可用")
}
