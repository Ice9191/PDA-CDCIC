package com.hxb.myandroidapp_1021.feature.overduealert.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.paging.PagedListController
import com.hxb.myandroidapp_1021.core.paging.model.PagedResult
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.OverdueAlertFilterState
import com.hxb.myandroidapp_1021.feature.overduealert.domain.repository.OverdueAlertRepository
import com.hxb.myandroidapp_1021.core.validation.filterDateError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * 超期告警列表：委托 [PagedListController] 管理分页与防闪屏缓存，自身维护页内搜索、筛选草稿与卡片展开状态。
 * 告警由系统定时任务生成，PDA 不提供处理入口。
 */
@HiltViewModel
class OverdueAlertListViewModel @Inject constructor(
    private val overdueAlertRepository: OverdueAlertRepository
) : ViewModel() {
    private val _localState = MutableStateFlow(OverdueAlertListUiState())

    private val pager = PagedListController(
        scope = viewModelScope,
        itemKey = { it.alarmId },
        isUnfiltered = {
            val f = _localState.value.filter
            f.handleStatus == null && f.startDate.isBlank() && f.endDate.isBlank()
        },
        fetchPage = { pageNo, pageSize ->
            val local = _localState.value
            val page = overdueAlertRepository.loadPage(
                pageNo = pageNo,
                pageSize = pageSize,
                filter = local.filter
            )
            PagedResult(
                records = page.records,
                pageNo = page.pageNo,
                pageSize = page.pageSize,
                total = page.total
            )
        }
    )

    val uiState: StateFlow<OverdueAlertListUiState> =
        combine(pager.state, _localState) { pagerState, local ->
            local.copy(pager = pagerState)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = OverdueAlertListUiState()
        )

    fun refresh() {
        pager.refresh()
    }

    fun loadMore() = pager.loadMore()

    fun retryLoadMore() = pager.loadMore(isRetry = true)

    fun dismissToast() = pager.dismissToast()

    fun onSearchQueryChange(value: String) {
        _localState.update { it.copy(searchQuery = value) }
    }

    fun showFilters() {
        _localState.update {
            it.copy(showFilters = true, draftFilter = it.filter, filterError = null)
        }
    }

    fun dismissFilters() {
        _localState.update { it.copy(showFilters = false, filterError = null) }
    }

    fun onFilterChange(filter: OverdueAlertFilterState) {
        _localState.update { it.copy(draftFilter = filter, filterError = null) }
    }

    fun resetFilters() {
        _localState.update { it.copy(draftFilter = OverdueAlertFilterState(), filterError = null) }
    }

    /**
     * 确认时校验发生时间区间并应用草稿，随后回到第 1 页重新查询。
     */
    fun applyFilters() {
        var applied = false
        _localState.update { state ->
            val error = filterDateError(state.draftFilter.startDate, state.draftFilter.endDate)
            if (error != null) {
                state.copy(filterError = error)
            } else {
                applied = true
                state.copy(filter = state.draftFilter, showFilters = false, filterError = null)
            }
        }
        if (applied) pager.reloadFromFirstPage()
    }

    fun toggleExpanded(alarmId: String) {
        _localState.update { state ->
            val expanded = state.expandedAlertIds
            state.copy(
                expandedAlertIds = if (alarmId in expanded) expanded - alarmId else expanded + alarmId
            )
        }
    }
}
