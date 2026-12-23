package com.hxb.myandroidapp_1021.feature.overduealert.presentation

import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.feature.overduealert.domain.enums.EOverdueAlertHandleStatus
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.MOverdueAlert

data class MOverdueAlertListFilter(
    val handleStatus: EOverdueAlertHandleStatus? = null, // 处理状态
    val startDate: String = "",                          // 开始日期
    val endDate: String = ""                             // 结束日期
)

/**
 * 超期告警列表状态：通用分页状态加上超期告警特有的页内搜索、筛选及卡片展开状态
 */
data class MOverdueAlertListUiState(
    val pager: PagedListState<MOverdueAlert> = PagedListState(),          // 列表分页状态
    val searchQuery: String = "",                                         // 页内搜索词
    val filter: MOverdueAlertListFilter = MOverdueAlertListFilter(),      // 已应用的筛选条件
    val draftFilter: MOverdueAlertListFilter = MOverdueAlertListFilter(), // 筛选草稿
    val filterError: String? = null,                                      // 筛选错误提示
    val expandedAlertIds: Set<String> = emptySet(),                       // 已展开的告警编号
    val showFilters: Boolean = false                                      // 是否显示筛选抽屉
) {
    /**
     * 在当前已加载列表中按告警号、借用人、工单号、借用单号、RFID 和物资描述组合匹配
     * TODO: 字段未确定：IF-005 告警查询接口无关键字查询参数，当前仅筛选已加载数据
     */
    fun filteredItems(): List<MOverdueAlert> {
        val query = searchQuery.trim()
        if (query.isEmpty() || pager.items.isEmpty()) return pager.items
        return pager.items.filter { alert ->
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
}
