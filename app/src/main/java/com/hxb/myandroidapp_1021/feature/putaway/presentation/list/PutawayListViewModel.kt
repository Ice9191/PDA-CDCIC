package com.hxb.myandroidapp_1021.feature.putaway.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.paging.PagedListController
import com.hxb.myandroidapp_1021.core.paging.model.PagedResult
import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayFilter
import com.hxb.myandroidapp_1021.feature.putaway.domain.repository.PutawayRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/**
 * 上架单列表
 */
@HiltViewModel
class PutawayListViewModel @Inject constructor(
    private val putawayRepository: PutawayRepository
) : ViewModel() {
    private val _localState = MutableStateFlow(MPutawayListUiState())

    private val pager = PagedListController(
        scope = viewModelScope,
        itemKey = { it.orderNo },
        isUnfiltered = {
            val local = _localState.value
            local.appliedKeyword.isEmpty() && local.selectedFilter == EPutawayFilter.ALL
        },
        fetchPage = { pageNo, pageSize ->
            val local = _localState.value
            val page = putawayRepository.loadPage(
                pageNo = pageNo,
                pageSize = pageSize,
                keyword = local.appliedKeyword,
                status = local.selectedFilter.status
            )
            PagedResult(
                records = page.records,
                pageNo = page.pageNo,
                pageSize = page.pageSize,
                total = page.total
            )
        }
    )

    val uiState: StateFlow<MPutawayListUiState> =
        combine(pager.state, _localState) { pagerState, local ->
            local.copy(pager = pagerState)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = MPutawayListUiState()
        )

    fun refresh() {
        pager.refresh { applyKeyword() }
    }

    fun onPutawaySubmitted() {
        applyKeyword()
        pager.reloadFromFirstPage(clearListFirst = false)
    }

    fun loadMore() = pager.loadMore()

    fun retryLoadMore() = pager.loadMore(isRetry = true)

    fun dismissToast() = pager.dismissToast()

    private fun applyKeyword() {
        _localState.update { it.copy(appliedKeyword = it.searchQuery.trim()) }
    }

    fun onSearchQueryChange(value: String) {
        if (_localState.value.searchQuery == value) return
        _localState.update { it.copy(searchQuery = value) }
        if (value.trim() == _localState.value.appliedKeyword) {
            pager.cancelDebouncedReload()
        } else {
            pager.scheduleDebouncedReload { applyKeyword() }
        }
    }

    fun clearSearchQuery() {
        val needsReload = _localState.value.appliedKeyword.isNotEmpty()
        _localState.update { it.copy(searchQuery = "", appliedKeyword = "") }
        if (needsReload) pager.reloadFromFirstPage() else pager.cancelDebouncedReload()
    }

    fun onFilterChange(value: EPutawayFilter) {
        if (_localState.value.selectedFilter == value) return
        _localState.update {
            it.copy(
                selectedFilter = value,
                appliedKeyword = it.searchQuery.trim()
            )
        }
        pager.reloadFromFirstPage()
    }
}
