package com.hxb.myandroidapp_1021.feature.tempborrow.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.paging.PagedListController
import com.hxb.myandroidapp_1021.core.paging.model.PagedResult
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowQueryField
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowStatus
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowCreateRequest
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.repository.TempBorrowRepository
import com.hxb.myandroidapp_1021.feedback.business.tempborrow.TempBorrowListFeedback
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TempBorrowListViewModel @Inject constructor(
    private val repository: TempBorrowRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MTempBorrowListUiState())
    // 防抖期间加载下一页仍沿用当前已生效的关键词
    private var appliedKeyword = ""
    private val pager = PagedListController(
        scope = viewModelScope,
        itemKey = { it.orderNo },
        isUnfiltered = { appliedKeyword.isEmpty() && _uiState.value.selectedTab == 0 },
        fetchPage = { pageNo, pageSize ->
            val local = _uiState.value
            val page = repository.loadOrders(
                pageNo = pageNo,
                pageSize = pageSize,
                keyword = appliedKeyword,
                status = ETempBorrowStatus.entries.getOrNull(local.selectedTab - 1)
            )
            PagedResult(page.records, page.pageNo, page.pageSize, page.total)
        }
    )

    val uiState: StateFlow<MTempBorrowListUiState> = combine(_uiState, pager.state) { state, page ->
        state.copy(pager = page)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MTempBorrowListUiState())

    fun refresh() {
        pager.refresh { appliedKeyword = _uiState.value.query.trim() }
    }

    fun reload() {
        appliedKeyword = _uiState.value.query.trim()
        pager.reloadFromFirstPage()
    }

    fun loadMore() = pager.loadMore()

    fun retryLoadMore() = pager.loadMore(isRetry = true)

    fun dismissToast() = pager.dismissToast()

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
        pager.scheduleDebouncedReload { appliedKeyword = value.trim() }
    }

    fun onTabSelected(value: Int) {
        _uiState.update { it.copy(selectedTab = value) }
        reload()
    }

    fun onBorrowerChange(value: String) {
        _uiState.update { it.copy(borrower = value) }
    }

    fun onWorkOrderChange(value: String) {
        _uiState.update { it.copy(workOrderNo = value) }
    }

    fun onWorkshopChange(value: String) {
        _uiState.update { it.copy(workshop = value) }
    }

    fun onWorkGroupChange(value: String) {
        _uiState.update { it.copy(workGroup = value) }
    }

    fun onRemarkChange(value: String) {
        _uiState.update { it.copy(remark = value) }
    }

    fun onQueryFieldClick(field: ETempBorrowQueryField) {
        _uiState.update {
            it.copy(queryField = field, queryKeyword = "")
        }
    }

    fun onQueryKeywordChange(value: String) {
        _uiState.update { it.copy(queryKeyword = value) }
    }

    fun onQueryOptionSelected(value: String) {
        _uiState.update { state ->
            val updated = when (state.queryField) {
                ETempBorrowQueryField.WORKSHOP -> state.copy(workshop = value)
                ETempBorrowQueryField.WORK_GROUP -> state.copy(workGroup = value)
                ETempBorrowQueryField.BORROWER -> state.copy(borrower = value)
                null -> state
            }
            updated.copy(queryField = null, queryKeyword = "")
        }
    }

    fun closeQueryDialog() {
        _uiState.update { it.copy(queryField = null, queryKeyword = "") }
    }


    fun startNewOrder() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            try {
                val options = repository.loadOptions()
                _uiState.update {
                    it.copy(
                        editing = true,
                        inventory = options.inventory,
                        workshopOptions = options.workshops,
                        workGroupOptions = options.workGroups,
                        borrowerOptions = options.borrowers,
                        selectedRfids = emptySet(),
                        borrower = "",
                        workOrderNo = "",
                        workshop = "",
                        workGroup = "",
                        remark = ""
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                pager.showToast(error.userMessage)
            } catch (_: Exception) {
                pager.showToast(TempBorrowListFeedback.OPTIONS_LOAD_FAILED)
            } finally {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    fun showList() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(editing = false, queryField = null) }
    }

    fun toggleTool(rfid: String) {
        _uiState.update { state ->
            if (state.isSubmitting || state.inventory.none { it.rfid == rfid }) {
                state
            } else {
                state.copy(
                    selectedRfids = if (rfid in state.selectedRfids) {
                        state.selectedRfids - rfid
                    } else {
                        state.selectedRfids + rfid
                    }
                )
            }
        }
    }

    fun saveOrder() {
        val state = _uiState.value
        if (state.isSubmitting) return
        val selectedRfids = state.selectedRfids
        val error = when {
            state.borrower.isBlank() -> TempBorrowListFeedback.BORROWER_REQUIRED
            state.inventory.none { it.rfid in selectedRfids } -> TempBorrowListFeedback.TOOL_REQUIRED
            else -> null
        }
        if (error != null) {
            pager.showToast(error)
            return
        }
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            try {
                repository.createOrder(
                    MTempBorrowCreateRequest(
                        workOrderNo = state.workOrderNo.trim(),
                        borrower = state.borrower.trim(),
                        workshop = state.workshop.trim(),
                        workGroup = state.workGroup.trim(),
                        remark = state.remark.trim(),
                        rfids = selectedRfids.toList()
                    )
                )
                _uiState.update {
                    it.copy(editing = false, query = "", selectedTab = 0, selectedRfids = emptySet())
                }
                reload()
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                pager.showToast(error.userMessage)
            } catch (_: Exception) {
                pager.showToast(TempBorrowListFeedback.SAVE_FAILED)
            } finally {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }
}
