package com.hxb.myandroidapp_1021.feature.picking.presentation.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.common.DisplayField
import com.hxb.myandroidapp_1021.core.ui.components.InputFieldOne
import com.hxb.myandroidapp_1021.core.ui.components.OrderList
import com.hxb.myandroidapp_1021.core.ui.components.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.PullToRefresh
import com.hxb.myandroidapp_1021.core.ui.components.QueryDialog
import com.hxb.myandroidapp_1021.core.ui.components.ScrollToTopButton
import com.hxb.myandroidapp_1021.core.ui.components.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.bar.FilterCountBar
import com.hxb.myandroidapp_1021.core.ui.components.button.CloseOrderButton
import com.hxb.myandroidapp_1021.core.ui.components.button.OrderActionButton
import com.hxb.myandroidapp_1021.core.ui.components.card.SelectableOrderCard
import com.hxb.myandroidapp_1021.core.ui.components.dialog.ClosePickingOrderDialog
import com.hxb.myandroidapp_1021.core.ui.components.drawer.OrderFilterDrawer
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingOrder
import com.hxb.myandroidapp_1021.feature.picking.presentation.scan.PickingScanViewModel
import kotlinx.coroutines.launch

@Composable
fun PickingListScreen(
    flowViewModel: PickingListViewModel,
    scanViewModel: PickingScanViewModel,
    onBackClick: () -> Unit = {},
    onStartPickClick: () -> Unit = {}
) {
    val uiState by flowViewModel.uiState.collectAsStateWithLifecycle()

    PickingListContent(
        uiState = uiState,
        onSearchQueryChange = flowViewModel::onSearchQueryChange,
        onRefresh = flowViewModel::refresh,
        onShowFilters = flowViewModel::showFilters,
        onSelectOrder = flowViewModel::selectOrder,
        onRequestCloseOrder = flowViewModel::requestCloseOrder,
        onDismissToast = flowViewModel::dismissToast,
        onBackClick = onBackClick,
        onStartPickClick = { order ->
            scanViewModel.selectOrder(order)
            onStartPickClick()
        }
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
            onStatusChange = { flowViewModel.onFilterChange(filter.copy(status = it)) },
            onStartDateChange = { flowViewModel.onFilterChange(filter.copy(startDate = it)) },
            onEndDateChange = { flowViewModel.onFilterChange(filter.copy(endDate = it)) },
            onWorkGroupClick = flowViewModel::openWorkGroupQuery,
            onReset = flowViewModel::resetFilters,
            onConfirm = flowViewModel::applyFilters,
            onDismiss = flowViewModel::dismissFilters
        )
    }
    if (uiState.showWorkGroupQuery) {
        QueryDialog(
            query = uiState.workGroupQuery,
            options = uiState.workGroupQueryOptions,
            searchPlaceholder = "搜索工班",
            onQueryChange = flowViewModel::onWorkGroupQueryChange,
            onSelect = flowViewModel::onWorkGroupQuerySelected,
            onDismiss = flowViewModel::dismissWorkGroupQuery
        )
    }
    val closingOrder = uiState.orders.firstOrNull { it.orderNo == uiState.closingOrderNo }
    if (closingOrder != null) {
        ClosePickingOrderDialog(
            remaining = closingOrder.pendingCount,
            onConfirm = flowViewModel::confirmCloseOrder,
            onDismiss = flowViewModel::dismissCloseOrder
        )
    }
}

@Composable
fun PickingListContent(
    uiState: MPickingListUiState,
    onSearchQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onShowFilters: () -> Unit,
    onSelectOrder: (String) -> Unit,
    onRequestCloseOrder: () -> Unit,
    onDismissToast: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onStartPickClick: (MPickingOrder) -> Unit = {}
) {
    val pageBg = MaterialTheme.colorScheme.background
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val showScrollToTopButton by remember {
        // 向下滑过 2 个条目再显示回到顶部按钮
        derivedStateOf { listState.firstVisibleItemIndex > 2 }
    }
    val orders = uiState.filteredOrders
    val selectedOrder = uiState.selectedOrder
    val canCloseSelected = selectedOrder != null &&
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
                InputFieldOne(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = "拣选单号 / 借用单号",
                    showClearButton = true
                )

                FilterCountBar(
                    count = orders.size,
                    onFilterClick = onShowFilters
                )

                PullToRefresh(
                    isRefreshing = uiState.isRefreshing,
                    hasLoaded = uiState.hasLoaded,
                    onRefresh = onRefresh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { refreshHeader ->
                    OrderList(
                        orders = if (uiState.hasLoaded) orders else emptyList(),
                        listState = listState,
                        emptyText = "",
                        modifier = Modifier.fillMaxSize(),
                        key = { it.orderNo },
                        header = refreshHeader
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
                                enabled = !selected && !closed && order.pendingCount > 0,
                                onClick = { onStartPickClick(order) }
                            )
                        }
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

            ScrollToTopButton(
                visible = showScrollToTopButton,
                onClick = { coroutineScope.launch { listState.animateScrollToItem(0) } },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 32.dp)
            )

            ToastNotification(
                message = uiState.toastMessage,
                notificationId = uiState.toastId,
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
            uiState = MPickingListUiState(hasLoaded = true, orders = listOf(order)),
            onSearchQueryChange = {},
            onRefresh = {},
            onShowFilters = {},
            onSelectOrder = {},
            onRequestCloseOrder = {}
        )
    }
}
