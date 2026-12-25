package com.hxb.myandroidapp_1021.feature.stockdetail.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.components.bar.FilterCountBar
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.card.StockDetailCard
import com.hxb.myandroidapp_1021.core.ui.components.dialog.ConfirmDialog
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.core.ui.components.drawer.DetailBottomDrawer
import com.hxb.myandroidapp_1021.core.ui.components.input.CalendarSelection
import com.hxb.myandroidapp_1021.core.ui.components.input.DropdownSelection
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.enums.EStockDetailQualityStatus
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.enums.EStockDetailStatus
import com.hxb.myandroidapp_1021.feedback.business.stockdetail.StockDetailListFeedback

@Composable
fun StockDetailListScreen(
    viewModel: StockDetailListViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val qualityColor: (String) -> Color = with(MaterialTheme.colorScheme) {
        { status ->
            when (status) {
                EStockDetailQualityStatus.GOOD.label -> primary
                EStockDetailQualityStatus.BAD.label -> error
                else -> onSurface
            }
        }
    }
    StockDetailListContent(
        qualityColor = qualityColor,
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onRetryLoadMore = viewModel::retryLoadMore,
        onSelectRecord = viewModel::selectRecord,
        onChangeCondition = viewModel::openConditionChange,
        onShowFilters = viewModel::showFilters,
        onDismissToast = viewModel::dismissToast,
        onBackClick = onBackClick
    )
    uiState.selectedRecord?.let { record ->
        DetailBottomDrawer(
            title = record.materialDesc,
            status = record.stockStatus,
            heading = "库存详情",
            fieldColor = { field ->
                if (field.label == "好坏件状态") qualityColor(record.qualityStatus) else Color.Unspecified
            },
            fields = listOf(
                DisplayField("RFID编码", record.rfidCode),
                DisplayField("物资编码", record.materialCode),
                DisplayField("物资描述", record.materialDesc),
                DisplayField("计量单位", record.unit),
                DisplayField("物资分类", record.category ?: "未提供"),
                DisplayField("库存状态", record.stockStatus),
                DisplayField("好坏件状态", record.qualityStatus),
                DisplayField("当前故障描述", record.faultDesc ?: "—"),
                DisplayField("仓库", record.warehouseName),
                DisplayField("货位", record.locator ?: "未提供"),
                DisplayField(
                    "是否送检", when (record.needCheck) {
                        true -> "是"
                        false -> "否"
                        null -> "未提供"
                    }
                ),
                DisplayField("送检周期", record.checkCycle ?: "—"),
                DisplayField("下次送检日期", record.nextCheckDate ?: "—"),
                DisplayField("最后盘点时间", record.lastStocktakeTime ?: "—"),
                DisplayField("最后更新时间", record.lastUpdateTime ?: "—")
            ),
            onDismiss = viewModel::dismissDetail
        )
    }
    if (uiState.showFilters) {
        val filter = uiState.draftFilter
        FilterDrawer(
            error = uiState.filterError,
            onReset = viewModel::resetFilters,
            onConfirm = viewModel::applyFilters,
            onDismiss = viewModel::dismissFilters,
            heightFraction = 0.75f
        ) {
            Text("库存状态", fontSize = 13.sp)
            DropdownSelection(
                options = EStockDetailStatus.entries,
                selected = filter.stockStatus,
                onSelect = { viewModel.onFilterChange(filter.copy(stockStatus = it)) },
                label = { it.label },
                contentDescription = "Show stock statuses"
            )
            Text("好坏件状态", fontSize = 13.sp)
            DropdownSelection(
                options = EStockDetailQualityStatus.entries,
                selected = filter.qualityStatus,
                onSelect = { viewModel.onFilterChange(filter.copy(qualityStatus = it)) },
                label = { it.label },
                contentDescription = "Show quality statuses"
            )
            Text("仓库", fontSize = 13.sp)
            OutlinedInputField(
                value = filter.warehouseName,
                onValueChange = { viewModel.onFilterChange(filter.copy(warehouseName = it)) },
                placeholder = "请输入仓库名称",
                modifier = Modifier.fillMaxWidth(),
                showSearchIcon = false,
                horizontalPadding = 0.dp
            )
            Text("货位", fontSize = 13.sp)
            OutlinedInputField(
                value = filter.locator,
                onValueChange = { viewModel.onFilterChange(filter.copy(locator = it)) },
                placeholder = "请输入货位",
                modifier = Modifier.fillMaxWidth(),
                showSearchIcon = false,
                horizontalPadding = 0.dp
            )
            Text("物资分类", fontSize = 13.sp)
            DropdownSelection(
                options = uiState.categoryOptions,
                selected = filter.category,
                onSelect = { viewModel.onFilterChange(filter.copy(category = it)) },
                contentDescription = "Show categories"
            )
            Text("物资描述", fontSize = 13.sp)
            OutlinedInputField(
                value = filter.materialDesc,
                onValueChange = { viewModel.onFilterChange(filter.copy(materialDesc = it)) },
                placeholder = "请输入物资描述",
                modifier = Modifier.fillMaxWidth(),
                showSearchIcon = false,
                horizontalPadding = 0.dp
            )
            Text("下次送检日期", fontSize = 13.sp)
            CalendarSelection(
                startDate = filter.startDate,
                endDate = filter.endDate,
                onStartDateSelect = { viewModel.onFilterChange(filter.copy(startDate = it)) },
                onEndDateSelect = { viewModel.onFilterChange(filter.copy(endDate = it)) }
            )
        }
    }
    uiState.conditionRecord?.let { record ->
        ConfirmDialog(
            title = "变更好坏件",
            confirmEnabled = uiState.pendingCondition != null && !uiState.isUpdatingQuality,
            dismissEnabled = !uiState.isUpdatingQuality,
            onConfirm = viewModel::confirmConditionChange,
            onDismiss = viewModel::dismissConditionChange
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(record.materialDesc)
                Text(
                    record.rfidCode,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                EStockDetailQualityStatus.entries.forEach { condition ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !uiState.isUpdatingQuality) {
                                viewModel.onConditionChange(condition)
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            modifier = Modifier
                                .size(18.dp)
                                .scale(0.8f),
                            checked = uiState.pendingCondition == condition,
                            onCheckedChange = null
                        )
                        Text(condition.label)
                    }
                }
                ToastNotification(
                    message = uiState.pager.toastMessage,
                    notificationId = uiState.pager.toastId,
                    onDismiss = viewModel::dismissToast
                )
            }
        }
    }
}

@Composable
private fun StockDetailListContent(
    qualityColor: (String) -> Color,
    uiState: MStockDetailListUiState,
    onSearchQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onSelectRecord: (String) -> Unit,
    onChangeCondition: (String) -> Unit,
    onShowFilters: () -> Unit,
    onDismissToast: () -> Unit,
    onBackClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val clearFocus = { focusManager.clearFocus() }
    val pager = uiState.pager
    val displayItems = remember(pager.items, uiState.searchQuery) { uiState.filteredItems() }

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = "库存明细",
                modifier = Modifier.pointerInput(Unit) { detectTapGestures(onTap = { clearFocus() }) },
                onBackClick = { clearFocus(); onBackClick() }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(Modifier.fillMaxSize()) {
                OutlinedInputField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = "物资编码 / 名称 / RFID",
                    showClearButton = true
                )

                FilterCountBar(
                    count = displayItems.size,
                    total = pager.overallTotal,
                    onFilterClick = { clearFocus(); onShowFilters() }
                )

                PagedOrderList(
                    state = pager,
                    items = displayItems,
                    key = { it.rfidCode },
                    emptyText = StockDetailListFeedback.EMPTY_STOCK_DETAIL,
                    loadMoreFailedText = StockDetailListFeedback.LOAD_MORE_FAILED,
                    noMoreDataText = StockDetailListFeedback.NO_MORE_DATA,
                    onRefresh = onRefresh,
                    onLoadMore = onLoadMore,
                    onRetryLoadMore = onRetryLoadMore,
                    autoLoadMore = uiState.searchQuery.isBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { record ->
                    val onCardClick = remember(record.rfidCode, onSelectRecord, focusManager) {
                        { focusManager.clearFocus(); onSelectRecord(record.rfidCode) }
                    }
                    val onCardConditionClick =
                        remember(record.rfidCode, onChangeCondition, focusManager) {
                            { focusManager.clearFocus(); onChangeCondition(record.rfidCode) }
                        }
                    StockDetailCard(
                        materialDesc = record.materialDesc,
                        stockStatus = record.stockStatus,
                        rfidCode = record.rfidCode,
                        materialCode = record.materialCode,
                        unit = record.unit,
                        warehouseName = record.warehouseName,
                        locator = record.locator,
                        qualityStatus = record.qualityStatus,
                        qualityColor = qualityColor(record.qualityStatus),
                        onClick = onCardClick,
                        onChangeCondition = onCardConditionClick
                    )
                }
            }

            ToastNotification(
                message = pager.toastMessage.takeIf { uiState.conditionRfid == null },
                notificationId = pager.toastId,
                onDismiss = onDismissToast,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StockDetailListContentPreview() {
    ToolSystemPdaProjectTheme {
        StockDetailListContent(
            uiState = MStockDetailListUiState(),
            qualityColor = { Color.Blue },
            onSearchQueryChange = {},
            onRefresh = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onSelectRecord = {},
            onChangeCondition = {},
            onShowFilters = {},
            onDismissToast = {},
            onBackClick = {}
        )
    }
}
