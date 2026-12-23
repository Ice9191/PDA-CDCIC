package com.hxb.myandroidapp_1021.feature.returns.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.paging.PagedListController
import com.hxb.myandroidapp_1021.core.paging.model.PagedResult
import com.hxb.myandroidapp_1021.feature.returns.domain.enums.EReturnFilter
import com.hxb.myandroidapp_1021.feature.returns.domain.repository.ReturnRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@HiltViewModel
class ReturnListViewModel @Inject constructor(
    private val repository: ReturnRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MReturnListUiState())
    // 防抖期间加载下一页仍沿用当前已生效的关键词
    private var appliedKeyword = ""
    private val pager = PagedListController(
        scope = viewModelScope,
        itemKey = { it.orderNo },
        isUnfiltered = { appliedKeyword.isEmpty() && _uiState.value.selectedFilter == EReturnFilter.ALL },
        fetchPage = { pageNo, pageSize ->
            val local = _uiState.value
            val page = repository.loadOrders(
                pageNo = pageNo,
                pageSize = pageSize,
                keyword = appliedKeyword,
                status = local.selectedFilter.status
            )
            PagedResult(page.records, page.pageNo, page.pageSize, page.total)
        }
    )

    val uiState: StateFlow<MReturnListUiState> = combine(_uiState, pager.state) { state, page ->
        state.copy(pager = page)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MReturnListUiState())

    fun refresh() {
        pager.refresh { appliedKeyword = _uiState.value.searchQuery.trim() }
    }

    fun reload() {
        appliedKeyword = _uiState.value.searchQuery.trim()
        pager.reloadFromFirstPage()
    }

    fun loadMore() = pager.loadMore()

    fun retryLoadMore() = pager.loadMore(isRetry = true)

    fun dismissToast() = pager.dismissToast()

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
        pager.scheduleDebouncedReload { appliedKeyword = value.trim() }
    }

    fun onFilterChange(value: EReturnFilter) {
        _uiState.update { it.copy(selectedFilter = value) }
        reload()
    }
}
