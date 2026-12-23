package com.hxb.myandroidapp_1021.feature.stockdetail.presentation

import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.enums.EStockDetailQualityStatus
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.enums.EStockDetailStatus
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.MStockDetail

// TODO: 字段未确定，IF-002 仅接收库存状态和仓库名称这两项筛选条件
data class MStockDetailListFilter(
    val stockStatus: EStockDetailStatus? = null,          // 库存状态
    val qualityStatus: EStockDetailQualityStatus? = null, // 好坏件状态
    val warehouseName: String = "",                       // 仓库名称
    val locator: String = "",                             // 货位
    val category: String? = null,                         // 物资分类
    val materialDesc: String = "",                        // 物资描述
    val startDate: String = "",                           // 开始日期
    val endDate: String = ""                              // 结束日期
)

/**
 * 库存明细列表状态：通用分页状态加上库存明细特有的搜索、筛选、详情及好坏件弹窗状态
 */
data class MStockDetailListUiState(
    val pager: PagedListState<MStockDetail> = PagedListState(),         // 列表分页状态
    val searchQuery: String = "",                                       // 页内搜索词
    val filter: MStockDetailListFilter = MStockDetailListFilter(),      // 已应用的筛选条件
    val draftFilter: MStockDetailListFilter = MStockDetailListFilter(), // 筛选草稿
    val filterError: String? = null,                                    // 筛选错误提示
    val categoryOptions: List<String> = emptyList(),                    // 物资分类选项
    val selectedRfid: String? = null,                                   // 查看详情的RFID
    val conditionRfid: String? = null,                                  // 待变更的RFID
    val pendingCondition: EStockDetailQualityStatus? = null,            // 待确认的好坏件状态
    val isUpdatingQuality: Boolean = false,                             // 是否正在提交好坏件变更
    val showFilters: Boolean = false                                    // 是否显示筛选抽屉
) {
    // 当前库存详情
    val selectedRecord: MStockDetail? get() = findRecord(selectedRfid)

    // 正在变更好坏件状态的库存记录
    val conditionRecord: MStockDetail? get() = findRecord(conditionRfid)

    /**
     * 在当前已加载列表中按物资编码、名称（materialDesc）和 RFID 编码匹配
     */
    fun filteredItems(): List<MStockDetail> {
        val query = searchQuery.trim()
        if (query.isEmpty() || pager.items.isEmpty()) return pager.items
        return pager.items.filter { record ->
            listOf(
                record.materialCode,
                record.materialDesc,
                record.rfidCode
            ).any { it.contains(query, ignoreCase = true) }
        }
    }

    private fun findRecord(rfid: String?): MStockDetail? {
        if (rfid == null) return null
        return pager.items.find { it.rfidCode == rfid }
    }
}
