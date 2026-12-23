package com.hxb.myandroidapp_1021.feature.otherpicking.presentation.list

import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingSourceType
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingStatus
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingOrder

data class MOtherPickingFilter(
    val sourceType: EOtherPickingSourceType? = null, // 来源类型
    val status: EOtherPickingStatus? = null          // 状态
)

data class MOtherPickingListUiState(
    val pager: PagedListState<MOtherPickingOrder> = PagedListState(), // 分页状态
    val searchQuery: String = "",                                     // 搜索关键词
    val filter: MOtherPickingFilter = MOtherPickingFilter(),          // 已应用筛选
    val draftFilter: MOtherPickingFilter = MOtherPickingFilter(),     // 筛选草稿
    val showFilters: Boolean = false                                  // 是否显示筛选抽屉
)
