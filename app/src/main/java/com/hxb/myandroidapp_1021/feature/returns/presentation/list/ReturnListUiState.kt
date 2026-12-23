package com.hxb.myandroidapp_1021.feature.returns.presentation.list

import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.feature.returns.domain.enums.EReturnFilter
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnOrder

data class MReturnListUiState(
    val pager: PagedListState<MReturnOrder> = PagedListState(), // 分页状态
    val searchQuery: String = "",                               // 搜索关键词
    val selectedFilter: EReturnFilter = EReturnFilter.ALL       // 当前筛选项
)
