package com.hxb.myandroidapp_1021.feedback.error

enum class SessionError(
    val code: String,
    val reason: String,
    val userMessage: String
) {
    EMPTY_TOKEN("AUTH-ERR-001", "登录响应凭证为空", "登录响应无效，请重试"),
    INVALID_EXPIRES_AT("AUTH-ERR-002", "登录响应过期时间无效", "登录响应无效，请重试"),
    EXPIRED_TOKEN("AUTH-ERR-003", "登录凭证已过期", "登录凭证已过期，请重新登录"),
    SERVER_CHANGED("AUTH-ERR-004", "保存会话时服务器地址已变更", NetworkError.SERVER_CHANGED.userMessage),
    CIPHER_FAILED("AUTH-ERR-005", "本地凭证加解密失败", NetworkError.SESSION_STORAGE_FAILURE.userMessage)
}
