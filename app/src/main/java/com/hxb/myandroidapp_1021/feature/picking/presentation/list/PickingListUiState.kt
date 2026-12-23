package com.hxb.myandroidapp_1021.feature.picking.presentation.list

import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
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
    val pager: PagedListState<MPickingOrder> = PagedListState(),     // 拣选单分页状态
    val searchQuery: String = "",                                    // 单号搜索关键词
    val filter: MPickingListFilter = MPickingListFilter(),           // 已应用的筛选条件
    val draftFilter: MPickingListFilter = MPickingListFilter(),      // 筛选抽屉中的草稿
    val showFilters: Boolean = false,                                // 是否显示筛选抽屉
    val filterError: String? = null,                                 // 筛选错误提示
    val showWorkGroupQuery: Boolean = false,                         // 是否显示工班查询弹窗
    val workGroupQuery: String = "",                                 // 工班查询关键词
    val workGroupQueryOptions: List<String> = emptyList(),           // 工班候选项
    val selectedOrderNo: String? = null,                             // 选中的拣选单号
    val closingOrderNo: String? = null,                              // 待确认关闭的拣选单号
    val isClosing: Boolean = false                                   // 是否正在提交关单
) {
    // 当前选中的拣选单
    val selectedOrder: MPickingOrder? get() = pager.items.firstOrNull { it.orderNo == selectedOrderNo }
}
