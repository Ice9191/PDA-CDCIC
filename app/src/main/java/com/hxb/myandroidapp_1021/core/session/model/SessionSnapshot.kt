package com.hxb.myandroidapp_1021.core.session.model

data class SessionSnapshot(
    val configuredBaseUrl: String?,   // 用户配置的服务器地址
    val session: StoredSession?       // 本地保存的登录会话
)
