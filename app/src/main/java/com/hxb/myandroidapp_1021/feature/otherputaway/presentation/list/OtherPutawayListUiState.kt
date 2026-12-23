package com.hxb.myandroidapp_1021.feature.otherputaway.presentation.list

import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawaySourceType
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawayStatus
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayOrder

data class MOtherPutawayFilter(
    val upstreamType: EOtherPutawaySourceType? = null, // 上游类型
    val status: EOtherPutawayStatus? = null            // 状态
)

data class MOtherPutawayListUiState(
    val pager: PagedListState<MOtherPutawayOrder> = PagedListState(), // 分页状态
    val searchQuery: String = "",                                     // 搜索关键词
    val filter: MOtherPutawayFilter = MOtherPutawayFilter(),          // 已应用筛选
    val draftFilter: MOtherPutawayFilter = MOtherPutawayFilter(),     // 筛选草稿
    val showFilters: Boolean = false                                  // 是否显示筛选抽屉
)
