package com.hxb.myandroidapp_1021.feature.dashboard.presentation

import androidx.annotation.DrawableRes
import com.hxb.myandroidapp_1021.R
import com.hxb.myandroidapp_1021.feature.dashboard.domain.model.MDashboardUser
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
 * 前端首页状态，连接结果及菜单配置不是数据库字段
 */
data class MDashboardUiState(
    val isLoading: Boolean = false,       // 是否正在加载
    val user: MDashboardUser? = null,     // 当前用户
    val serverConnected: Boolean = false, // 服务器是否已连接
    val isLoggingOut: Boolean = false,    // 是否正在退出
    val errorMessage: String? = null      // 错误提示
) {
    // 仅显示分组与菜单项均获授权且本版本支持的入口
    val menuSections: List<MDashboardMenuGroup>
        get() = user?.menuPermissions.orEmpty().mapNotNull { section ->
            if (!section.allowed) return@mapNotNull null

            val items = section.items.mapNotNull item@{ item ->
                if (!item.allowed) return@item null
                val (route, iconRes) = menuDestinations[item.route] ?: return@item null
                MDashboardMenuEntry(title = item.title, iconRes = iconRes, route = route)
            }
            if (items.isEmpty()) null else MDashboardMenuGroup(title = section.title, items = items)
        }

    // 工作台顶部的服务器连接提示
    val serverText: String
        get() = if (serverConnected) "服务器已连接" else "服务器未连接"
}

data class MDashboardMenuEntry(
    val title: String = "",                  // 标题
    @param:DrawableRes val iconRes: Int = 0, // 菜单图标
    val route: Any? = null                   // 页面路由
)

data class MDashboardMenuGroup(
    val title: String = "",                            // 标题
    val items: List<MDashboardMenuEntry> = emptyList() // 菜单项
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
