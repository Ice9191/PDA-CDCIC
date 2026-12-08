package com.hxb.myandroidapp_1021.feature.stockdetail.presentation

import com.hxb.myandroidapp_1021.core.ui.common.PagedListState
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockDetail
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockDetailFilterState

/**
 * 库存明细列表状态：通用分页状态加上库存明细特有的搜索、筛选、详情及好坏件弹窗状态。
 */
data class StockDetailListUiState(
    val pager: PagedListState<StockDetail> = PagedListState(),
    val searchQuery: String = "",
    val filter: StockDetailFilterState = StockDetailFilterState(),
    val draftFilter: StockDetailFilterState = StockDetailFilterState(),
    val filterError: String? = null,
    val categoryOptions: List<String> = emptyList(),
    val selectedRfid: String? = null,
    val conditionRfid: String? = null,
    val pendingCondition: String = "",
    val showFilters: Boolean = false
) {
    val selectedRecord: StockDetail? get() = findRecord(selectedRfid)
    val conditionRecord: StockDetail? get() = findRecord(conditionRfid)

    private fun findRecord(rfid: String?): StockDetail? {
        if (rfid == null) return null
        return pager.pages.values.asSequence().flatten().find { it.rfidCode == rfid }
    }
}
