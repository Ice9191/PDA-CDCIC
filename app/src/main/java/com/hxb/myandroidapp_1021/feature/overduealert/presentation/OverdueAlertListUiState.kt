package com.hxb.myandroidapp_1021.feature.overduealert.presentation

import com.hxb.myandroidapp_1021.core.ui.common.PagedListState
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.OverdueAlert
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.OverdueAlertFilterState

/**
 * 超期告警列表状态：通用分页状态加上超期告警特有的页内搜索、筛选及卡片展开状态。
 */
data class OverdueAlertListUiState(
    val pager: PagedListState<OverdueAlert> = PagedListState(),
    val searchQuery: String = "",
    val filter: OverdueAlertFilterState = OverdueAlertFilterState(),
    val draftFilter: OverdueAlertFilterState = OverdueAlertFilterState(),
    val filterError: String? = null,
    val expandedAlertIds: Set<String> = emptySet(),
    val showFilters: Boolean = false
) {
    /**
     * 在当前已加载分页内按告警号、借用人、工单号、借用单号、RFID 和物资描述组合匹配。
     * TODO: 字段未确定：IF-005 告警查询接口无关键字查询参数，当前仅筛选已加载页内数据。
     */
    fun filteredPager(): PagedListState<OverdueAlert> {
        val query = searchQuery.trim()
        if (query.isEmpty() || pager.pages.isEmpty()) return pager
        return pager.copy(
            pages = pager.pages.mapValues { (_, records) ->
                records.filter { alert ->
                    listOfNotNull(
                        alert.alarmId,
                        alert.borrower,
                        alert.workOrderNo,
                        alert.borrowNo,
                        alert.rfidCode,
                        alert.materialDesc
                    ).any { it.contains(query, ignoreCase = true) }
                }
            }
        )
    }
}
