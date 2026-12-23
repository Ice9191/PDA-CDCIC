package com.hxb.myandroidapp_1021.feature.dashboard.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDDashboardMenuItem(
    val route: String,   // 页面路由
    val title: String,   // 标题
    val allowed: Boolean // 是否已授权
)
