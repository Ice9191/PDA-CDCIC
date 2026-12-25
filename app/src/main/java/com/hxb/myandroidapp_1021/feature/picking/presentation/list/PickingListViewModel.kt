package com.hxb.myandroidapp_1021.feature.picking.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.paging.PagedListController
import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.core.paging.model.PagedResult
import com.hxb.myandroidapp_1021.core.utils.dateRangeError
import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.repository.PickingRepository
import com.hxb.myandroidapp_1021.feedback.business.picking.PickingListFeedback
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class PickingListViewModel @Inject constructor(
    private val pickingRepository: PickingRepository
) : ViewModel() {
    private val localState = MutableStateFlow(MPickingListUiState())
    private var appliedKeyword = ""
    private var workGroupJob: Job? = null
    private val pager = PagedListController(
        scope = viewModelScope,
        itemKey = { it.orderNo },
        isUnfiltered = { appliedKeyword.isEmpty() && localState.value.filter == MPickingListFilter() },
        fetchPage = { pageNo, pageSize ->
            val filter = localState.value.filter
            val page = pickingRepository.loadOrders(
                pageNo = pageNo,
                pageSize = pageSize,
                keyword = appliedKeyword,
                status = filter.status,
                workGroup = filter.workGroup,
                beginDate = filter.startDate,
                endDate = filter.endDate
            )
            PagedResult(page.records, page.pageNo, page.pageSize, page.total)
        }
    )

    val uiState: StateFlow<MPickingListUiState> = combine(localState, pager.state) { local, page ->
        local.copy(pager = page)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MPickingListUiState())

    fun refresh() {
        pager.refresh { applyKeyword() }
    }

    fun loadMore() = pager.loadMore()

    fun retryLoadMore() = pager.loadMore(isRetry = true)

    fun dismissToast() = pager.dismissToast()

    private fun applyKeyword() {
        appliedKeyword = localState.value.searchQuery.trim()
        localState.update { it.copy(selectedOrderNo = null, closingOrderNo = null) }
    }

    fun onSearchQueryChange(value: String) {
        if (localState.value.searchQuery == value) return
        localState.update {
            it.copy(
                searchQuery = value,
                selectedOrderNo = null,
                closingOrderNo = null
            )
        }
        pager.scheduleDebouncedReload { applyKeyword() }
    }

    /**
     * 打开筛选抽屉时把已应用条件复制成草稿，取消或关闭不会影响列表
     */
    fun showFilters() {
        localState.update {
            it.copy(
                showFilters = true,
                draftFilter = it.filter,
                filterError = null
            )
        }
    }

    fun dismissFilters() {
        workGroupJob?.cancel()
        localState.update {
            it.copy(
                showFilters = false,
                filterError = null,
                showWorkGroupQuery = false,
                workGroupQuery = ""
            )
        }
    }

    fun onFilterChange(filter: MPickingListFilter) {
        localState.update { it.copy(draftFilter = filter, filterError = null) }
    }

    fun resetFilters() {
        localState.update { it.copy(draftFilter = MPickingListFilter(), filterError = null) }
    }

    /**
     * 打开工班查询弹窗，每次打开清空上一次的搜索关键字
     */
    fun openWorkGroupQuery() {
        localState.update { it.copy(showWorkGroupQuery = true, filterError = null) }
        onWorkGroupQueryChange("")
    }

    fun onWorkGroupQueryChange(value: String) {
        workGroupJob?.cancel()
        localState.update { it.copy(workGroupQuery = value, workGroupQueryOptions = emptyList()) }
        workGroupJob = viewModelScope.launch {
            if (value.isNotBlank()) delay(400.milliseconds)
            try {
                // 弹窗按名称选择，逐页追加候选项，避免遗漏后续页工班
                val names = mutableListOf<String>()
                var pageNo = 1
                do {
                    val page = pickingRepository.loadWorkGroups(
                        value,
                        pageNo,
                        PagedListState.DEFAULT_PAGE_SIZE
                    )
                    ensureActive()
                    names.addAll(page.records)
                    localState.update { it.copy(workGroupQueryOptions = names.distinct()) }
                    pageNo++
                } while (page.records.isNotEmpty() && names.size < page.total)
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                ensureActive()
                localState.update {
                    it.copy(
                        showWorkGroupQuery = false,
                        filterError = error.userMessage
                    )
                }
            } catch (_: Exception) {
                ensureActive()
                localState.update {
                    it.copy(
                        showWorkGroupQuery = false,
                        filterError = PickingListFeedback.WORK_GROUP_LOAD_FAILED
                    )
                }
            }
        }
    }

    /**
     * 把弹窗选中的工班写回筛选草稿并关闭弹窗
     */
    fun onWorkGroupQuerySelected(value: String) {
        workGroupJob?.cancel()
        localState.update {
            it.copy(
                draftFilter = it.draftFilter.copy(workGroup = value),
                showWorkGroupQuery = false,
                workGroupQuery = ""
            )
        }
    }

    fun dismissWorkGroupQuery() {
        workGroupJob?.cancel()
        localState.update { it.copy(showWorkGroupQuery = false, workGroupQuery = "") }
    }

    /**
     * 确认时校验日期范围并应用草稿，关闭抽屉不会修改已应用的条件
     */
    fun applyFilters() {
        val draft = localState.value.draftFilter
        val error = dateRangeError(draft.startDate, draft.endDate)
        if (error != null) {
            localState.update { it.copy(filterError = error) }
            return
        }
        localState.update { it.copy(filter = draft, showFilters = false, filterError = null) }
        reload()
    }

    private fun reload() {
        applyKeyword()
        pager.reloadFromFirstPage()
    }

    /**
     * 选中单据用于关闭操作，再次点击同一单据取消选中
     */
    fun selectOrder(orderNo: String) {
        localState.update {
            it.copy(selectedOrderNo = if (it.selectedOrderNo == orderNo) null else orderNo)
        }
    }

    /**
     * 已关闭或没有剩余未拣选明细的单据不允许关闭
     */
    fun requestCloseOrder() {
        val state = localState.value
        val order = pager.findRecord { it.orderNo == state.selectedOrderNo } ?: return
        if (state.isClosing || order.status == EPickingStatus.CLOSED || order.pendingCount <= 0) return
        localState.update { it.copy(closingOrderNo = order.orderNo) }
    }

    fun dismissCloseOrder() {
        localState.update { it.copy(closingOrderNo = null) }
    }

    fun confirmCloseOrder() {
        val orderNo = localState.value.closingOrderNo ?: return
        localState.update {
            it.copy(
                closingOrderNo = null,
                selectedOrderNo = null,
                isClosing = true
            )
        }
        viewModelScope.launch {
            try {
                pickingRepository.closeOrder(orderNo)
                reload()
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                pager.showToast(error.userMessage)
            } catch (_: Exception) {
                pager.showToast(PickingListFeedback.CLOSE_ORDER_FAILED)
            } finally {
                localState.update { it.copy(isClosing = false) }
            }
        }
    }

    fun onPickingSubmitted() {
        reload()
        pager.showToast(PickingListFeedback.PICKING_SUCCESS)
    }
}
