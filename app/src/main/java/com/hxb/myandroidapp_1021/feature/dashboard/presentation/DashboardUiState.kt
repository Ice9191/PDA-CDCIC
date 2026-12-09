package com.hxb.myandroidapp_1021.feature.dashboard.presentation

import androidx.annotation.DrawableRes
import com.hxb.myandroidapp_1021.R
import com.hxb.myandroidapp_1021.feature.dashboard.domain.model.DashboardData
import com.hxb.myandroidapp_1021.feature.dashboard.domain.model.MenuSectionPermission
import com.hxb.myandroidapp_1021.navigation.OtherPickingList
import com.hxb.myandroidapp_1021.navigation.OtherPutawayList
import com.hxb.myandroidapp_1021.navigation.OverdueAlertList
import com.hxb.myandroidapp_1021.navigation.PickingList
import com.hxb.myandroidapp_1021.navigation.PutawayList
import com.hxb.myandroidapp_1021.navigation.ReturnList
import com.hxb.myandroidapp_1021.navigation.StockDetailList
import com.hxb.myandroidapp_1021.navigation.TempBorrow
import com.hxb.myandroidapp_1021.navigation.TempReturn

/**
 * 前端首页状态，连接结果及菜单配置不是数据库字段。
 */
data class DashboardUiState(
    val isLoading: Boolean = false,
    val user: DashboardData? = null,
    val serverConnected: Boolean = false,
    val menuSections: List<MenuSectionData> = emptyList(),
    val isLoggingOut: Boolean = false,
    val errorMessage: String? = null
) {
    val serverText: String
        get() = if (serverConnected) "服务器已连接" else "服务器未连接"
}

data class MenuItemData(
    val title: String,
    @param:DrawableRes val iconRes: Int,
    val route: Any
)

data class MenuSectionData(
    val title: String,
    val items: List<MenuItemData>
)

private val menuDestinations: Map<String, Pair<Any, Int>> = mapOf(
    "PutawayList" to (PutawayList to R.drawable.ic_putaway),
    "PickingList" to (PickingList to R.drawable.ic_picking),
    "ReturnList" to (ReturnList to R.drawable.ic_return_putaway),
    "TempBorrow" to (TempBorrow to R.drawable.ic_temp_borrow),
    "TempReturn" to (TempReturn to R.drawable.ic_temp_return),
    "OtherPickingList" to (OtherPickingList to R.drawable.ic_other_picking),
    "OtherPutawayList" to (OtherPutawayList to R.drawable.ic_other_putaway),
    "StockDetailList" to (StockDetailList to R.drawable.ic_stock_detail),
    "OverdueAlertList" to (OverdueAlertList to R.drawable.ic_overdue_alert)
)

/**
 * 原首页固定展示全部菜单，按系统文档“权限管理”改为同时检查模块与功能点授权。
 * 仅展示当前版本已有对应页面的入口，保留后端返回的标题和顺序。
 */
internal fun List<MenuSectionPermission>.toMenuSections(): List<MenuSectionData> =
    mapNotNull { section ->
        if (!section.allowed) return@mapNotNull null

        val items = section.items.mapNotNull item@{ item ->
            if (!item.allowed) return@item null
            val (route, iconRes) = menuDestinations[item.route] ?: return@item null
            MenuItemData(title = item.title, iconRes = iconRes, route = route)
        }
        if (items.isEmpty()) null else MenuSectionData(title = section.title, items = items)
    }
