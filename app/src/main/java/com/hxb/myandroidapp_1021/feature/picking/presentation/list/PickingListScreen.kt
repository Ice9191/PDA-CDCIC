package com.hxb.myandroidapp_1021.feature.picking.presentation.list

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.paging.model.PagedListState
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.bar.FilterCountBar
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.button.CloseOrderButton
import com.hxb.myandroidapp_1021.core.ui.components.button.OrderActionButton
import com.hxb.myandroidapp_1021.core.ui.components.card.SelectableOrderCard
import com.hxb.myandroidapp_1021.core.ui.components.dialog.ClosePickingOrderDialog
import com.hxb.myandroidapp_1021.core.ui.components.dialog.QueryDialog
import com.hxb.myandroidapp_1021.core.ui.components.drawer.OrderFilterDrawer
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingOrder
import com.hxb.myandroidapp_1021.feedback.business.picking.PickingListFeedback

@Composable
fun PickingListScreen(
    viewModel: PickingListViewModel,
    onBackClick: () -> Unit = {},
    onStartPickClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PickingListContent(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onRefresh = viewModel::refresh,
        onShowFilters = viewModel::showFilters,
        onSelectOrder = viewModel::selectOrder,
        onRequestCloseOrder = viewModel::requestCloseOrder,
        onDismissToast = viewModel::dismissToast,
        onBackClick = onBackClick,
        onLoadMore = viewModel::loadMore,
        onRetryLoadMore = viewModel::retryLoadMore,
        onStartPickClick = onStartPickClick
    )
    if (uiState.showFilters) {
        val filter = uiState.draftFilter
        OrderFilterDrawer(
            statuses = EPickingStatus.entries,
            status = filter.status,
            statusLabel = { it.label },
            workGroup = filter.workGroup,
            startDate = filter.startDate,
            endDate = filter.endDate,
            error = uiState.filterError,
            onStatusChange = { viewModel.onFilterChange(filter.copy(status = it)) },
            onStartDateChange = { viewModel.onFilterChange(filter.copy(startDate = it)) },
            onEndDateChange = { viewModel.onFilterChange(filter.copy(endDate = it)) },
            onWorkGroupClick = viewModel::openWorkGroupQuery,
            onReset = viewModel::resetFilters,
            onConfirm = viewModel::applyFilters,
            onDismiss = viewModel::dismissFilters
        )
    }
    if (uiState.showWorkGroupQuery) {
        QueryDialog(
            query = uiState.workGroupQuery,
            options = uiState.workGroupQueryOptions,
            searchPlaceholder = "搜索工班",
            onQueryChange = viewModel::onWorkGroupQueryChange,
            onSelect = viewModel::onWorkGroupQuerySelected,
            onDismiss = viewModel::dismissWorkGroupQuery
        )
    }
    val closingOrder = uiState.pager.items.firstOrNull { it.orderNo == uiState.closingOrderNo }
    if (closingOrder != null) {
        ClosePickingOrderDialog(
            message = PickingListFeedback.closeOrderConfirm(remaining = closingOrder.pendingCount),
            onConfirm = viewModel::confirmCloseOrder,
            onDismiss = viewModel::dismissCloseOrder
        )
    }
}

@Composable
private fun PickingListContent(
    uiState: MPickingListUiState,
    onSearchQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onShowFilters: () -> Unit,
    onSelectOrder: (String) -> Unit,
    onRequestCloseOrder: () -> Unit,
    onDismissToast: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onStartPickClick: (String) -> Unit = {}
) {
    val pageBg = MaterialTheme.colorScheme.background
    val pager = uiState.pager
    val selectedOrder = uiState.selectedOrder
    val canCloseSelected = !uiState.isClosing && selectedOrder != null &&
            selectedOrder.status != EPickingStatus.CLOSED && selectedOrder.pendingCount > 0

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = pageBg,
        topBar = {
            TopAppBar(
                title = "拣选单",
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedInputField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = "拣选单号 / 借用单号",
                    showClearButton = true
                )

                FilterCountBar(
                    count = pager.total,
                    onFilterClick = onShowFilters
                )

                PagedOrderList(
                    state = pager,
                    items = pager.items,
                    key = { it.orderNo },
                    emptyText = "",
                    loadMoreFailedText = PickingListFeedback.LOAD_MORE_FAILED,
                    noMoreDataText = PickingListFeedback.NO_MORE_DATA,
                    onRefresh = onRefresh,
                    onLoadMore = onLoadMore,
                    onRetryLoadMore = onRetryLoadMore,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { order ->
                    val selected = uiState.selectedOrderNo == order.orderNo
                    val closed = order.status == EPickingStatus.CLOSED
                    val statusField = DisplayField("单据状态", order.status.label)
                    SelectableOrderCard(
                        title = order.orderNo,
                        statusField = statusField,
                        selected = selected,
                        closed = closed,
                        fields = listOf(
                            DisplayField("借用单号", order.borrowOrderNo),
                            statusField,
                            DisplayField("车间", order.workshop),
                            DisplayField("工班", order.workGroup),
                            DisplayField("借用人", order.borrower),
                            DisplayField("计划日期", order.plannedDate.ifBlank { "-" })
                        ),
                        progress = OrderProgress("拣选进度", order.pickedCount, order.totalCount),
                        onSelect = { onSelectOrder(order.orderNo) }
                    ) {
                        OrderActionButton(
                            text = "开始拣选",
                            enabled = !uiState.isClosing && !selected && !closed && order.pendingCount > 0,
                            onClick = { onStartPickClick(order.orderNo) }
                        )
                    }
                }
            }

            CloseOrderButton(
                visible = canCloseSelected,
                onClick = onRequestCloseOrder,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 84.dp)
            )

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
private fun PickingListPreview() {
    val order = MPickingOrder(
        borrowOrderNo = "JY-001",
        orderNo = "JX-001",
        workshop = "检修车间",
        workGroup = "一班",
        borrower = "张三",
        plannedDate = "2026-12-21",
        createdBy = "库管员",
        createdAt = "2026-12-20",
        updatedBy = "库管员",
        updatedAt = "2026-12-20",
        status = EPickingStatus.UNPICKED,
        details = emptyList()
    )
    ToolSystemPdaProjectTheme {
        PickingListContent(
            uiState = MPickingListUiState(
                pager = PagedListState(hasLoaded = true, items = listOf(order), total = 1)
            ),
            onSearchQueryChange = {},
            onRefresh = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onShowFilters = {},
            onSelectOrder = {},
            onRequestCloseOrder = {}
        )
    }
}
