package com.hxb.myandroidapp_1021.feature.tempborrow.presentation.list

import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowQueryField
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowInventoryItem
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowOrder

data class MTempBorrowListUiState(
    val pager: PagedListState<MTempBorrowOrder> = PagedListState(), // 分页状态
    val query: String = "",                                         // 搜索关键词
    val inventory: List<MTempBorrowInventoryItem> = emptyList(),    // 在库器具
    val editing: Boolean = false,                                   // 是否正在新建
    val selectedTab: Int = 0,                                       // 选项卡索引
    val borrower: String = "",                                      // 借用人
    val workOrderNo: String = "",                                   // 工单号
    val workshop: String = "",                                      // 车间
    val workGroup: String = "",                                     // 工班
    val remark: String = "",                                        // 备注
    val selectedRfids: Set<String> = emptySet(),                    // 已选器具编码
    val isSubmitting: Boolean = false,                              // 是否正在提交
    val workshopOptions: List<String> = emptyList(),                // 车间选项
    val workGroupOptions: List<String> = emptyList(),               // 工班选项
    val borrowerOptions: List<String> = emptyList(),                // 借用人选项
    val queryField: ETempBorrowQueryField? = null,                  // 当前查询字段
    val queryKeyword: String = ""                                   // 选项搜索词
) {
    // 已选器具
    val selectedTools: List<MTempBorrowInventoryItem>
        get() = inventory.filter { it.rfid in selectedRfids }

    // 当前字段候选项
    val queryOptions: List<String>
        get() {
            val options = when (queryField) {
                ETempBorrowQueryField.WORKSHOP -> workshopOptions
                ETempBorrowQueryField.WORK_GROUP -> workGroupOptions
                ETempBorrowQueryField.BORROWER -> borrowerOptions
                null -> emptyList()
            }
            val keyword = queryKeyword.trim()
            return if (keyword.isEmpty()) {
                options
            } else {
                options.filter { it.contains(keyword, ignoreCase = true) }
            }
        }
}
