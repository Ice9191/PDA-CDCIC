package com.hxb.myandroidapp_1021.feature.stockdetail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.core.paging.PagedListController
import com.hxb.myandroidapp_1021.core.paging.model.PagedResult
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.QualityStatus
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockDetail
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockDetailFilterState
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.repository.StockDetailRepository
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
 * 库存明细列表：委托 [PagedListController] 管理分页与防闪屏缓存，自身维护页内搜索、筛选草稿与弹窗状态。
 */
@HiltViewModel
class StockDetailListViewModel @Inject constructor(
    private val stockDetailRepository: StockDetailRepository
) : ViewModel() {
    private val _localState = MutableStateFlow(StockDetailListUiState())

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
            val local = _localState.value
            val page = stockDetailRepository.loadPage(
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
        },
        onPageLoaded = { records, isReset ->
            _localState.update { state ->
                val base = if (isReset) emptyList() else state.categoryOptions
                state.copy(categoryOptions = mergeCategories(base, records))
            }
        }
    )

    val uiState: StateFlow<StockDetailListUiState> =
        combine(pager.state, _localState) { pagerState, local ->
            local.copy(pager = pagerState)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = StockDetailListUiState()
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

    fun onFilterChange(filter: StockDetailFilterState) {
        _localState.update { it.copy(draftFilter = filter, filterError = null) }
    }

    fun resetFilters() {
        _localState.update { it.copy(draftFilter = StockDetailFilterState(), filterError = null) }
    }

    /**
     * 确认时校验日期范围并应用草稿，随后回到第 1 页重新查询。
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

    fun selectRecord(rfid: String) {
        _localState.update { it.copy(selectedRfid = rfid) }
    }

    fun dismissDetail() {
        _localState.update { it.copy(selectedRfid = null) }
    }

    fun openConditionChange(rfid: String) {
        val record = pager.findRecord { it.rfidCode == rfid } ?: return
        _localState.update {
            it.copy(conditionRfid = rfid, pendingCondition = record.qualityStatus)
        }
    }

    fun onConditionChange(value: String) {
        _localState.update { it.copy(pendingCondition = value) }
    }

    fun dismissConditionChange() {
        _localState.update { it.copy(conditionRfid = null, pendingCondition = "") }
    }

    /**
     * 暂仅本地预览好坏件变更；IF-002 文档未包含好坏件修改接口，待后端提供后再接真实请求。
     */
    fun confirmConditionChange() {
        // TODO: 字段未确定：好坏件变更接口、权限及故障描述联动规则，待工器具库接口提供后接入。
        val local = _localState.value
        val targetRfid = local.conditionRfid ?: return
        if (pager.findRecord { it.rfidCode == targetRfid } == null ||
            local.pendingCondition !in listOf(QualityStatus.GOOD.label, QualityStatus.BAD.label)
        ) {
            return
        }
        pager.updateItems { items ->
            items.map {
                if (it.rfidCode == targetRfid) it.copy(qualityStatus = local.pendingCondition) else it
            }
        }
        _localState.update { it.copy(conditionRfid = null, pendingCondition = "") }
        pager.showToast("好坏件变更成功")
    }

    private fun mergeCategories(existing: List<String>, records: List<StockDetail>): List<String> =
        (existing + records.mapNotNull { it.category?.takeIf(String::isNotBlank) }).distinct()
}
