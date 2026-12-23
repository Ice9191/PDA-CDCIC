package com.hxb.myandroidapp_1021.feature.tempborrow.presentation.searchtools

import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowInventoryItem

data class MTempBorrowSearchToolsUiState(
    val toolQuery: String = "",                                  // 器具搜索词
    val inventory: List<MTempBorrowInventoryItem> = emptyList(), // 在库器具
    val selectedRfids: Set<String> = emptySet()                  // 已选器具编码
) {
    // 搜索结果
    val visibleInventory: List<MTempBorrowInventoryItem>
        get() {
            val keyword = toolQuery.trim()
            if (keyword.isEmpty()) return emptyList()
            return inventory.filter { item ->
                listOf(item.rfid, item.itemCode, item.description).any {
                    it.contains(keyword, ignoreCase = true)
                }
            }
        }
}
