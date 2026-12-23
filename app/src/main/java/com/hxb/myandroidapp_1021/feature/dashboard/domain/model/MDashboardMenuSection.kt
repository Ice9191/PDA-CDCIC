package com.hxb.myandroidapp_1021.feature.dashboard.domain.model

data class MDashboardMenuSection(
    val title: String,                  // 标题
    val allowed: Boolean,               // 是否已授权
    val items: List<MDashboardMenuItem> // 菜单项
)
