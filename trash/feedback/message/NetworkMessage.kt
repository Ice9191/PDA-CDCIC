package com.hxb.myandroidapp_1021.feedback.message

enum class NetworkMessage(
    val code: String,
    val userMessage: String
) {
    SERVER_NOT_CONFIGURED("NET-011", "请先配置服务器"),
    SERVER_CHANGED("NET-012", "服务器已切换，请重新登录"),
    SESSION_STORAGE_FAILURE("NET-013", "无法读写本地登录会话，请重试"),
    BAD_REQUEST("NET-010", "参数/格式错误"),
    UNAUTHORIZED("NET-001", "鉴权失败"),
    FORBIDDEN("NET-005", "当前账号没有执行此操作的权限"),
    NOT_FOUND("NET-006", "业务对象不存在"),
    SERVER_ERROR("NET-009", "对方系统异常"),
    SERVICE_UNAVAILABLE("NET-007", "服务不可用"),
    OTHER_HTTP_ERROR("NET-003", "请求失败，请稍后重试"),
    BUSINESS("NET-008", "业务请求失败"),
    TIMEOUT("NET-002", "请求超时，请稍后重试"),
    TRANSPORT("NET-004", "网络连接异常，请检查网络后重试"),
    INVALID_RESPONSE("NET-014", "服务器响应无效，请稍后重试");

    companion object {
        private fun fromCodeOrNull(
            code: Int
        ): NetworkMessage? = when (code) {
            400 -> BAD_REQUEST
            401 -> UNAUTHORIZED
            404 -> NOT_FOUND
            503 -> SERVICE_UNAVAILABLE
            in 500..599 -> SERVER_ERROR
            else -> null
        }

        fun fromStatusCode(
            statusCode: Int
        ): NetworkMessage = when (statusCode) {
            403 -> FORBIDDEN
            else -> fromCodeOrNull(statusCode) ?: OTHER_HTTP_ERROR
        }

        fun fromBusinessCode(
            code: Int
        ): NetworkMessage {
            val normalized = if (code in 10000..99999) code / 100 else code
            return fromCodeOrNull(normalized) ?: BUSINESS
        }
    }
}
