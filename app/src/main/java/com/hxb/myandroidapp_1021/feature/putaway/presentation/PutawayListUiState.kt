package com.hxb.myandroidapp_1021.feature.putaway.presentation

import com.hxb.myandroidapp_1021.core.ui.common.PagedListState
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayOrder
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayOrderStatus

/**
 * 列表状态筛选；全部表示不限制状态，其余与上架单的三个展示状态一一对应。
 */
enum class PutawayFilter(val status: PutawayOrderStatus? = null) {
    ALL(),
    PENDING(PutawayOrderStatus.PENDING),
    PARTIALLY(PutawayOrderStatus.PARTIALLY),
    COMPLETED(PutawayOrderStatus.COMPLETED);

    val label: String get() = status?.label ?: "全部"
}

/**
 * 上架列表页的通用分页状态、服务端关键字/状态筛选和当前选中单据。
 */
data class PutawayListUiState(
    val pager: PagedListState<PutawayOrder> = PagedListState(),
    val searchQuery: String = "",
    val appliedKeyword: String = "",
    val selectedFilter: PutawayFilter = PutawayFilter.ALL,
    val appliedFilter: PutawayFilter = PutawayFilter.ALL,
    val selectedOrderNo: String? = null
) {
    val selectedOrder: PutawayOrder?
        get() = selectedOrderNo?.let { orderNo ->
            pager.pages.values.asSequence().flatten().firstOrNull { it.orderNo == orderNo }
        }
}
