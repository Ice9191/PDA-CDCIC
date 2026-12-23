package com.hxb.myandroidapp_1021.feature.dashboard.domain.model

data class MDashboardMenuItem(
    val route: String,   // 页面路由
    val title: String,   // 标题
    val allowed: Boolean // 是否已授权
)
