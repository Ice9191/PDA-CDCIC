package com.hxb.myandroidapp_1021.feature.putaway.presentation.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.common.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.bar.OrderFilterRow
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.card.OrderCard
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayFilter

@Composable
fun PutawayListScreen(
    viewModel: PutawayListViewModel,
    onBackClick: () -> Unit = {},
    onStartPutawayClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PutawayListContent(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onClearSearchQuery = viewModel::clearSearchQuery,
        onFilterChange = viewModel::onFilterChange,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onRetryLoadMore = viewModel::retryLoadMore,
        onDismissToast = viewModel::dismissToast,
        onBackClick = onBackClick,
        onStartPutawayClick = onStartPutawayClick
    )
}

@Composable
private fun PutawayListContent(
    uiState: MPutawayListUiState,
    onSearchQueryChange: (String) -> Unit,
    onClearSearchQuery: () -> Unit = { onSearchQueryChange("") },
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit = {},
    onRetryLoadMore: () -> Unit = {},
    onDismissToast: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onStartPutawayClick: (String) -> Unit = {},
    onFilterChange: (EPutawayFilter) -> Unit = {}
) {
    val pageBg = MaterialTheme.colorScheme.background
    val focusManager = LocalFocusManager.current
    val clearFocus = { focusManager.clearFocus() }
    val pager = uiState.pager

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = pageBg,
        topBar = {
            TopAppBar(
                title = "上架单",
                onBackClick = { clearFocus(); onBackClick() }
            )
        }
    ) { paddingValues ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedInputField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = "上架单号 / 入库单号",
                    showClearButton = true,
                    onClear = onClearSearchQuery
                )

                OrderFilterRow(
                    filterOptions = EPutawayFilter.entries.map { it.label },
                    selectedFilterIndex = uiState.selectedFilter.ordinal,
                    onFilterChange = {
                        clearFocus()
                        onFilterChange(EPutawayFilter.entries[it])
                    },
                    countText = "已加载 ${pager.items.size} / ${pager.overallTotal} 条"
                )

                PagedOrderList(
                    state = pager,
                    items = pager.items,
                    key = { it.orderNo },
                    emptyText = "暂无上架单",
                    onRefresh = onRefresh,
                    onLoadMore = onLoadMore,
                    onRetryLoadMore = onRetryLoadMore,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { order ->
                    OrderCard(
                        title = order.orderNo,
                        status = order.status.label,
                        fields = listOf(
                            DisplayField("入库单号", order.inboundOrderNo),
                            DisplayField("仓库", order.warehouse.ifBlank { "-" }),
                            DisplayField("上架人", order.operator.ifBlank { "-" }),
                            DisplayField("上架时间", order.putawayTime.ifBlank { "-" })
                        ),
                        progress = OrderProgress(
                            "上架进度",
                            order.completedCount,
                            order.totalCount
                        ),
                        actionText = "开始上架",
                        onAction = {
                            clearFocus()
                            onStartPutawayClick(order.orderNo)
                        }
                    )
                }
            }

            ToastNotification(
                message = pager.toastMessage,
                notificationId = pager.toastId,
                onDismiss = onDismissToast,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PutawayListContentPreview() {
    ToolSystemPdaProjectTheme {
        PutawayListContent(
            uiState = MPutawayListUiState(),
            onSearchQueryChange = {},
            onRefresh = {}
        )
    }
}
