package com.hxb.myandroidapp_1021.feature.stockdetail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.paging.PagedListController
import com.hxb.myandroidapp_1021.core.paging.model.PagedResult
import com.hxb.myandroidapp_1021.core.utils.dateRangeError
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.enums.EStockDetailQualityStatus
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.MStockDetail
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.repository.StockDetailRepository
import com.hxb.myandroidapp_1021.feedback.business.stockdetail.StockDetailListFeedback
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

/**
 * 库存明细列表：委托 PagedListController 管理分页与防闪屏缓存，自身维护页内搜索、筛选草稿与弹窗状态
 */
@HiltViewModel
class StockDetailListViewModel @Inject constructor(
    private val stockDetailRepository: StockDetailRepository
) : ViewModel() {
    private val _localState = MutableStateFlow(MStockDetailListUiState())

    private val pager = PagedListController(
        scope = viewModelScope,
        itemKey = { it.rfidCode },
        isUnfiltered = {
            val f = _localState.value.filter
            f.stockStatus == null &&
                f.qualityStatus == null &&
                f.warehouseName.isBlank() &&
                f.locator.isBlank() &&
                f.category.isNullOrBlank() &&
                f.materialDesc.isBlank() &&
                f.startDate.isBlank() &&
                f.endDate.isBlank()
        },
        fetchPage = { pageNo, pageSize ->
            val filter = _localState.value.filter
            val page = stockDetailRepository.loadPage(
                pageNo = pageNo,
                pageSize = pageSize,
                stockStatus = filter.stockStatus,
                warehouseName = filter.warehouseName
            )
            PagedResult(
                records = page.records,
                pageNo = page.pageNo,
                pageSize = page.pageSize,
                total = page.total
            )
        },
        onPageLoaded = { records, isReset ->
            _localState.update { state ->
                val base = if (isReset) emptyList() else state.categoryOptions
                state.copy(categoryOptions = mergeCategories(base, records))
            }
        }
    )

    val uiState: StateFlow<MStockDetailListUiState> =
        combine(pager.state, _localState) { pagerState, local ->
            local.copy(pager = pagerState)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = MStockDetailListUiState()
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

    fun onFilterChange(filter: MStockDetailListFilter) {
        _localState.update { it.copy(draftFilter = filter, filterError = null) }
    }

    fun resetFilters() {
        _localState.update { it.copy(draftFilter = MStockDetailListFilter(), filterError = null) }
    }

    /**
     * 确认时校验日期范围并应用草稿，随后回到第 1 页重新查询
     */
    fun applyFilters() {
        var applied = false
        _localState.update { state ->
            val error = dateRangeError(state.draftFilter.startDate, state.draftFilter.endDate)
            if (error != null) {
                state.copy(filterError = error)
            } else {
                applied = true
                state.copy(filter = state.draftFilter, showFilters = false, filterError = null)
            }
        }
        if (applied) pager.reloadFromFirstPage()
    }

    fun selectRecord(rfid: String) {
        _localState.update { it.copy(selectedRfid = rfid) }
    }

    fun dismissDetail() {
        _localState.update { it.copy(selectedRfid = null) }
    }

    fun openConditionChange(rfid: String) {
        if (pager.state.value.isRefreshing) return
        val record = pager.findRecord { it.rfidCode == rfid } ?: return
        val quality = EStockDetailQualityStatus.entries.firstOrNull { it.label == record.qualityStatus }
        _localState.update {
            it.copy(conditionRfid = rfid, pendingCondition = quality)
        }
    }

    fun onConditionChange(value: EStockDetailQualityStatus) {
        _localState.update { it.copy(pendingCondition = value) }
    }

    fun dismissConditionChange() {
        _localState.update { it.copy(conditionRfid = null, pendingCondition = null) }
    }

    fun confirmConditionChange() {
        val state = _localState.value
        if (state.isUpdatingQuality) return
        val rfid = state.conditionRfid ?: return
        val quality = state.pendingCondition ?: return
        if (pager.findRecord { it.rfidCode == rfid } == null) return

        _localState.update { it.copy(isUpdatingQuality = true) }
        viewModelScope.launch {
            try {
                val updated = stockDetailRepository.updateQuality(rfid, quality)
                pager.updateItems { items ->
                    items.map { if (it.rfidCode == rfid) updated else it }
                }
                dismissConditionChange()
                pager.showToast(StockDetailListFeedback.QUALITY_UPDATE_SUCCESS)
            } catch (error: CancellationException) {
                throw error
            } catch (error: NetworkException) {
                pager.showToast(error.userMessage)
            } catch (_: Exception) {
                pager.showToast(StockDetailListFeedback.QUALITY_UPDATE_FAILED)
            } finally {
                _localState.update { it.copy(isUpdatingQuality = false) }
            }
        }
    }

    private fun mergeCategories(existing: List<String>, records: List<MStockDetail>): List<String> =
        (existing + records.mapNotNull { it.category?.takeIf(String::isNotBlank) }).distinct()
}
