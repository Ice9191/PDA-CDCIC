package com.hxb.myandroidapp_1021.core.session.model

import okhttp3.HttpUrl
import kotlin.time.Instant

class ActiveSession(
    val baseUrl: HttpUrl,         // 登录时使用的服务器地址
    val token: String,            // 网络请求使用的登录凭证
    val expiresAt: Instant,       // 登录凭证到期时间
    val encryptedToken: String    // 清除会话时用于比对的本地密文
)
