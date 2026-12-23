package com.hxb.myandroidapp_1021.feature.dashboard.domain.model

data class MDashboardUser(
    val userName: String,                            // 用户姓名
    val userRole: String,                            // 用户角色
    val expiresAt: String,                           // 会话到期时间
    val menuPermissions: List<MDashboardMenuSection> // 菜单分组权限
)
