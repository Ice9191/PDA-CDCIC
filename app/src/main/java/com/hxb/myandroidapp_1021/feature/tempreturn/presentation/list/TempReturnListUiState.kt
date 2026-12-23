package com.hxb.myandroidapp_1021.feature.tempreturn.presentation.list

import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.model.MTempReturnOrder

data class MTempReturnListUiState(
    val pager: PagedListState<MTempReturnOrder> = PagedListState(), // 分页状态
    val query: String = "",                                         // 搜索关键词
    val selectedTab: Int = 0                                        // 选项卡索引
)
