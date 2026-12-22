package com.hxb.myandroidapp_1021.core.session.model

data class StoredSession(
    val baseUrl: String,          // 登录时使用的服务器地址
    val encryptedToken: String,   // 加密后的登录凭证
    val expiresAt: String         // 登录凭证到期时间
)
