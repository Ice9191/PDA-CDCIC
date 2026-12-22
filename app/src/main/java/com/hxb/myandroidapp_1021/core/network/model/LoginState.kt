package com.hxb.myandroidapp_1021.core.network.model

data class LoginState(
    val isRestoring: Boolean = true,    // 是否正在恢复登录会话
    val isSignedIn: Boolean = false,    // 是否已登录
    val message: String? = null         // 登录提示消息
)
