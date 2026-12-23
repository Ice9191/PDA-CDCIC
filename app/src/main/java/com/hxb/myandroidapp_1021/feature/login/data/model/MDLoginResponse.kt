package com.hxb.myandroidapp_1021.feature.login.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDLoginResponse(
    val userName: String, // 用户姓名
    val userRole: String, // 用户角色
    val token: String,    // 会话令牌
    val expiresAt: String // 会话到期时间
)
