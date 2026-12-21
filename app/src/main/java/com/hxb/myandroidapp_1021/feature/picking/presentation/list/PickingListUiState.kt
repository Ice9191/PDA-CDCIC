package com.hxb.myandroidapp_1021.feature.picking.presentation.list

import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingOrder

/**
 * 拣选单筛选条件
 */
data class MPickingListFilter(
    val status: EPickingStatus? = null,    // 单据状态
    val workGroup: String? = null,         // 工班
    val startDate: String = "",            // 开始日期
    val endDate: String = ""               // 结束日期
)

/**
 * 拣选列表页面状态
 */
data class MPickingListUiState(
    val isRefreshing: Boolean = false,                             // 是否正在刷新
    val hasLoaded: Boolean = false,                                // 是否已完成首次加载
    val searchQuery: String = "",                                  // 单号搜索关键词
    val orders: List<MPickingOrder> = emptyList(),                 // 全部拣选单
    val filter: MPickingListFilter = MPickingListFilter(),         // 已应用的筛选条件
    val draftFilter: MPickingListFilter = MPickingListFilter(),    // 筛选抽屉中的草稿
    val showFilters: Boolean = false,                              // 是否显示筛选抽屉
    val filterError: String? = null,                               // 筛选错误提示
    val showWorkGroupQuery: Boolean = false,                       // 是否显示工班查询弹窗
    val workGroupQuery: String = "",                               // 工班查询关键词
    val selectedOrderNo: String? = null,                           // 选中的拣选单号
    val closingOrderNo: String? = null,                            // 待确认关闭的拣选单号
    val toastMessage: String? = null,                              // 提示消息
    val toastId: Int = 0                                           // 消息序号
) {
    // 当前选中的拣选单
    val selectedOrder: MPickingOrder? get() = orders.firstOrNull { it.orderNo == selectedOrderNo }

    // 按关键词过滤后的工班候选项
    val workGroupQueryOptions: List<String>
        get() {
            val keyword = workGroupQuery.trim()
            return orders.map { it.workGroup }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
                .filter { keyword.isEmpty() || it.contains(keyword, ignoreCase = true) }
        }

    // 符合搜索词和已应用筛选条件的拣选单
    val filteredOrders: List<MPickingOrder>
        get() {
            val query = searchQuery.trim()
            return orders.filter { order ->
                val matchesQuery = query.isEmpty() ||
                        order.orderNo.contains(query, ignoreCase = true) ||
                        order.borrowOrderNo.contains(query, ignoreCase = true)

                // 计划日期只比较年月日，空日期不受范围限制。
                val date = order.plannedDate.take(10)
                val matchesDate = date.isBlank() ||
                        ((filter.startDate.isBlank() || date >= filter.startDate) &&
                                (filter.endDate.isBlank() || date <= filter.endDate))

                matchesQuery && matchesDate &&
                        (filter.status == null || order.status == filter.status) &&
                        (filter.workGroup == null || order.workGroup == filter.workGroup)
            }
        }
}
