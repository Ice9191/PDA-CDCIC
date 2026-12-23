package com.hxb.myandroidapp_1021.feature.putaway.presentation.list

import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayFilter
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayOrder

data class MPutawayListUiState(
    val pager: PagedListState<MPutawayOrder> = PagedListState(), // 分页结果及加载状态
    val searchQuery: String = "",                                // 当前搜索内容
    val appliedKeyword: String = "",                             // 已应用的单号关键词
    val selectedFilter: EPutawayFilter = EPutawayFilter.ALL      // 当前生效的状态筛选
)
