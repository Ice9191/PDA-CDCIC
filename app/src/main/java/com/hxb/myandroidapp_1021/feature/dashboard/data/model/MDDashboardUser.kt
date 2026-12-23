package com.hxb.myandroidapp_1021.feature.dashboard.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDDashboardUser(
    val userName: String,                             // 用户姓名
    val userRole: String,                             // 用户角色
    val expiresAt: String,                            // 会话到期时间
    val menuPermissions: List<MDDashboardMenuSection> // 菜单分组权限
)
