package com.hxb.myandroidapp_1021.feature.otherputaway.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.paging.PagedListController
import com.hxb.myandroidapp_1021.core.paging.model.PagedResult
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.repository.OtherPutawayRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@HiltViewModel
class OtherPutawayListViewModel @Inject constructor(
    private val repository: OtherPutawayRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MOtherPutawayListUiState())
    // 防抖期间加载下一页仍沿用当前已生效的关键词
    private var appliedKeyword = ""
    private val pager = PagedListController(
        scope = viewModelScope,
        itemKey = { it.putawayOrderNo },
        isUnfiltered = { appliedKeyword.isEmpty() && _uiState.value.filter == MOtherPutawayFilter() },
        fetchPage = { pageNo, pageSize ->
            val local = _uiState.value
            val page = repository.loadOrders(
                pageNo = pageNo,
                pageSize = pageSize,
                keyword = appliedKeyword,
                status = local.filter.status,
                upstreamType = local.filter.upstreamType
            )
            PagedResult(page.records, page.pageNo, page.pageSize, page.total)
        }
    )

    val uiState: StateFlow<MOtherPutawayListUiState> = combine(_uiState, pager.state) { state, page ->
        state.copy(pager = page)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MOtherPutawayListUiState())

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

    fun showFilters() {
        _uiState.update { it.copy(showFilters = true, draftFilter = it.filter) }
    }

    fun dismissFilters() {
        _uiState.update { it.copy(showFilters = false) }
    }

    fun onFilterChange(filter: MOtherPutawayFilter) {
        _uiState.update { it.copy(draftFilter = filter) }
    }

    fun resetFilters() = onFilterChange(MOtherPutawayFilter())

    fun applyFilters() {
        _uiState.update { it.copy(filter = it.draftFilter, showFilters = false) }
        reload()
    }
}
