package com.hxb.myandroidapp_1021.feature.dashboard.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDDashboardMenuSection(
    val title: String,                   // 标题
    val allowed: Boolean,                // 是否已授权
    val items: List<MDDashboardMenuItem> // 菜单项
)
