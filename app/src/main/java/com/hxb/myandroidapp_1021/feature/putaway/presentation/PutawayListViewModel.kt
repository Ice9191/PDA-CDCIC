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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

private const val QUERY_DEBOUNCE_MS = 400L

/**
 * 上架单列表：委托 [PagedListController] 管理服务端分页，自身维护关键字与状态筛选的防抖检索及当前选中单据。
 */
@HiltViewModel
class PutawayListViewModel @Inject constructor(
    private val putawayRepository: PutawayRepository
) : ViewModel() {
    private val _localState = MutableStateFlow(PutawayListUiState())
    private var queryDebounceJob: Job? = null
    private var lastRefreshMark: TimeMark? = null

    private val pager = PagedListController(
        scope = viewModelScope,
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
     * 下拉刷新（首次进入不延迟；已刷新过时 400ms 内及刷新中不重复触发）。
     */
    fun refresh() {
        val currentPager = pager.state.value
        if (currentPager.isRefreshing) return
        if (currentPager.hasLoaded && lastRefreshMark?.let { it.elapsedNow() < QUERY_DEBOUNCE_MS.milliseconds } == true) {
            return
        }
        queryDebounceJob?.cancel()
        lastRefreshMark = TimeSource.Monotonic.markNow()
        _localState.update {
            it.copy(
                appliedKeyword = it.searchQuery.trim(),
                appliedFilter = it.selectedFilter
            )
        }
        pager.refresh()
    }

    fun onPageSelected(pageNo: Int) = pager.onPageSelected(pageNo)

    fun onPageInputChange(raw: String) = pager.onPageInputChange(raw)

    fun onPageSizeChange(newSize: Int) = pager.onPageSizeChange(newSize)

    fun dismissToast() = pager.dismissToast()

    /**
     * 搜索框输入防抖 400ms 后触发一次下拉刷新并请求服务端分页检索。
     */
    fun onSearchQueryChange(value: String) {
        if (_localState.value.searchQuery == value) return
        _localState.update { it.copy(searchQuery = value) }
        scheduleDebouncedQueryReload()
    }

    /**
     * 状态筛选防抖 400ms 后触发一次下拉刷新并请求服务端分页检索。
     */
    fun onFilterChange(value: PutawayFilter) {
        if (_localState.value.selectedFilter == value) return
        _localState.update { it.copy(selectedFilter = value) }
        scheduleDebouncedQueryReload()
    }

    private fun scheduleDebouncedQueryReload() {
        val snapshot = _localState.value
        val targetKeyword = snapshot.searchQuery.trim()
        val targetFilter = snapshot.selectedFilter
        queryDebounceJob?.cancel()
        if (pager.state.value.hasLoaded &&
            targetKeyword == snapshot.appliedKeyword &&
            targetFilter == snapshot.appliedFilter
        ) {
            return
        }
        queryDebounceJob = viewModelScope.launch {
            delay(QUERY_DEBOUNCE_MS.milliseconds)
            _localState.update {
                it.copy(
                    appliedKeyword = targetKeyword,
                    appliedFilter = targetFilter
                )
            }
            pager.reloadFromFirstPage()
        }
    }

    fun selectOrder(order: PutawayOrder) {
        _localState.update { it.copy(selectedOrderNo = order.orderNo) }
    }

    /**
     * 列表+明细拆分模式下列表条目默认不携带 details；单件确认后同步更新当前页进度与状态，返回列表时立即反映结果。
     */
    fun confirmItem(request: PutawayRequest): Boolean {
        val order = _localState.value.selectedOrder ?: return false
        if (order.orderNo != request.orderNo || request.location.isBlank() || request.operator.isBlank()) {
            return false
        }
        val putawayTime =
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        pager.updatePages { pages ->
            pages.mapValues { (_, records) ->
                records.map { current ->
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
        }
        return true
    }
}
