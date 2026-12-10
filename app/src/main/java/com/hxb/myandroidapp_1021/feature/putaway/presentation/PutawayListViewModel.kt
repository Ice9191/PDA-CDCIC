package com.hxb.myandroidapp_1021.feature.putaway.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.ui.common.PagedListController
import com.hxb.myandroidapp_1021.core.ui.common.PagedResult
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayDetailStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayOrder
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayOrderStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayRequest
import com.hxb.myandroidapp_1021.feature.putaway.domain.repository.PutawayRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * 上架单列表：委托 [PagedListController] 管理增量分页与防抖重查，自身维护关键字与状态筛选及当前选中单据。
 */
@HiltViewModel
class PutawayListViewModel @Inject constructor(
    private val putawayRepository: PutawayRepository
) : ViewModel() {
    private val _localState = MutableStateFlow(PutawayListUiState())

    private val pager = PagedListController(
        scope = viewModelScope,
        itemKey = { it.orderNo },
        isUnfiltered = {
            val local = _localState.value
            local.appliedKeyword.isEmpty() && local.appliedFilter == PutawayFilter.ALL
        },
        fetchPage = { pageNo, pageSize ->
            val local = _localState.value
            val page = putawayRepository.loadPage(
                pageNo = pageNo,
                pageSize = pageSize,
                keyword = local.appliedKeyword,
                status = local.appliedFilter.status
            )
            PagedResult(
                records = page.records,
                pageNo = page.pageNo,
                pageSize = page.pageSize,
                total = page.total
            )
        }
    )

    val uiState: StateFlow<PutawayListUiState> =
        combine(pager.state, _localState) { pagerState, local ->
            local.copy(pager = pagerState)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = PutawayListUiState()
        )

    /**
     * 下拉刷新（复用控制器 400ms 防抖与刷新中防重保护）。
     */
    fun refresh() {
        pager.refresh {
            _localState.update {
                it.copy(
                    appliedKeyword = it.searchQuery.trim(),
                    appliedFilter = it.selectedFilter
                )
            }
        }
    }

    fun loadMore() = pager.loadMore()

    fun retryLoadMore() = pager.loadMore(isRetry = true)

    fun dismissToast() = pager.dismissToast()

    /**
     * 搜索框输入防抖 400ms 后清空列表并触发顶部刷新，重新请求服务端第 1 页。
     */
    fun onSearchQueryChange(value: String) {
        if (_localState.value.searchQuery == value) return
        _localState.update { it.copy(searchQuery = value) }
        scheduleDebouncedQueryReload()
    }

    /**
     * 一键清空搜索关键字并立即生效：若当前尚未按关键字查询过则仅取消防抖，否则立刻清空列表并刷新第 1 页。
     */
    fun clearSearchQuery() {
        val snapshot = _localState.value
        if (snapshot.searchQuery.isEmpty() && snapshot.appliedKeyword.isEmpty()) {
            pager.cancelDebouncedReload()
            return
        }
        _localState.update {
            it.copy(
                searchQuery = "",
                appliedKeyword = "",
                appliedFilter = it.selectedFilter
            )
        }
        val pagerState = pager.state.value
        if ((pagerState.hasLoaded || pagerState.isRefreshing) && snapshot.appliedKeyword.isEmpty()) {
            pager.cancelDebouncedReload()
            return
        }
        pager.reloadFromFirstPage(clearListFirst = true)
    }

    /**
     * 状态筛选立即生效：取消待执行的搜索防抖，清空列表并触发顶部刷新请求服务端第 1 页。
     */
    fun onFilterChange(value: PutawayFilter) {
        val snapshot = _localState.value
        if (snapshot.selectedFilter == value) return
        val targetKeyword = snapshot.searchQuery.trim()
        _localState.update {
            it.copy(
                selectedFilter = value,
                appliedKeyword = targetKeyword,
                appliedFilter = value
            )
        }
        if (pager.state.value.hasLoaded &&
            targetKeyword == snapshot.appliedKeyword &&
            value == snapshot.appliedFilter
        ) {
            pager.cancelDebouncedReload()
            return
        }
        pager.reloadFromFirstPage(clearListFirst = true)
    }

    private fun scheduleDebouncedQueryReload() {
        val snapshot = _localState.value
        val targetKeyword = snapshot.searchQuery.trim()
        val targetFilter = snapshot.selectedFilter
        if (pager.state.value.hasLoaded &&
            targetKeyword == snapshot.appliedKeyword &&
            targetFilter == snapshot.appliedFilter
        ) {
            pager.cancelDebouncedReload()
            return
        }
        pager.scheduleDebouncedReload(clearListFirst = true) {
            _localState.update {
                it.copy(
                    appliedKeyword = targetKeyword,
                    appliedFilter = targetFilter
                )
            }
        }
    }

    fun selectOrder(order: PutawayOrder) {
        _localState.update { it.copy(selectedOrderNo = order.orderNo) }
    }

    /**
     * 列表+明细拆分模式下列表条目默认不携带 details；单件确认后同步更新已加载列表中的进度与状态，返回列表时立即反映结果。
     */
    fun confirmItem(request: PutawayRequest): Boolean {
        val order = _localState.value.selectedOrder ?: return false
        if (order.orderNo != request.orderNo || request.location.isBlank() || request.operator.isBlank()) {
            return false
        }
        val putawayTime =
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        pager.updateItems { items ->
            items.map { current ->
                if (current.orderNo != request.orderNo) {
                    current
                } else {
                    val updatedDetails = current.details.map { item ->
                        if (item.lineNo == request.lineNo && item.rfid == request.rfid) {
                            item.copy(status = PutawayDetailStatus.COMPLETED)
                        } else {
                            item
                        }
                    }
                    val nextTotal = current.displayTotalCount.coerceAtLeast(1)
                    val nextCompleted = if (updatedDetails.isNotEmpty()) {
                        updatedDetails.count { it.isCompleted }
                    } else {
                        (current.completedCount + 1).coerceAtMost(nextTotal)
                    }
                    current.copy(
                        details = updatedDetails,
                        completedCount = nextCompleted,
                        totalCount = nextTotal,
                        status = if (nextCompleted >= nextTotal) {
                            PutawayOrderStatus.COMPLETED
                        } else {
                            PutawayOrderStatus.PARTIALLY
                        },
                        operator = request.operator,
                        putawayTime = putawayTime
                    )
                }
            }
        }
        return true
    }
}
