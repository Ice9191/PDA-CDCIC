package com.hxb.myandroidapp_1021.feature.login.presentation

import com.hxb.myandroidapp_1021.feature.login.domain.model.MLoginUser

/**
 * 前端表单状态，密码可见性、加载及错误信息不由后端提供
 */
data class MLoginUiState(
    val username: String = "",               // 登录账号
    val password: String = "",               // 登录密码
    val passwordVisible: Boolean = false,    // 密码是否可见
    val isLoading: Boolean = false,          // 是否正在加载
    val usernameError: Boolean = false,      // 账号是否缺失
    val passwordError: Boolean = false,      // 密码是否缺失
    val notificationMessage: String? = null, // 提示内容
    val notificationId: Int = 0,             // 提示序号
    val user: MLoginUser? = null             // 当前用户
)
