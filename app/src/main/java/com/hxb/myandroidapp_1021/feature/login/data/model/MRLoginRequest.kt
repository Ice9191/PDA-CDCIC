package com.hxb.myandroidapp_1021.feature.login.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRLoginRequest(
    val username: String, // 登录账号
    val password: String  // 登录密码
)
