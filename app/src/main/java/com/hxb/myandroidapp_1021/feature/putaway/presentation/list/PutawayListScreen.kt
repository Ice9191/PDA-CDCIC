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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.bar.OrderFilterRow
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.card.OrderCard
import com.hxb.myandroidapp_1021.core.ui.components.drawer.DetailBottomDrawer
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayFilter
import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayOrderStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayOrder
import com.hxb.myandroidapp_1021.feedback.business.putaway.PutawayListFeedback

private val EPutawayOrderStatus.colors
    get() = when (this) {
        EPutawayOrderStatus.PENDING -> AppColors.PrimaryContainer to AppColors.Primary
        EPutawayOrderStatus.PARTIALLY -> AppColors.InspectionBackground to AppColors.InspectionText
        EPutawayOrderStatus.COMPLETED -> AppColors.ReadBackground to AppColors.ReadText
    }

private val EPutawayOrderStatus.actionText: String
    get() = when (this) {
        EPutawayOrderStatus.PENDING -> "开始上架"
        EPutawayOrderStatus.PARTIALLY -> "继续上架"
        EPutawayOrderStatus.COMPLETED -> "查看"
    }

private val MPutawayOrder.displayFields: List<DisplayField>
    get() = listOf(
        DisplayField("入库单号", inboundOrderNo.ifBlank { "-" }),
        DisplayField("仓库", warehouse.ifBlank { "-" }),
        DisplayField("上架人", operator.ifBlank { "-" }),
        DisplayField("上架时间", putawayTime.ifBlank { "-" })
    )

@Composable
fun PutawayListScreen(
    viewModel: PutawayListViewModel,
    onBackClick: () -> Unit = {},
    onStartPutawayClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var detailOrderNo by remember(uiState.searchQuery, uiState.selectedFilter) {
        mutableStateOf<String?>(null)
    }

    PutawayListContent(
        uiState = uiState,
        onViewDetails = { detailOrderNo = it },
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

    uiState.pager.items.firstOrNull { it.orderNo == detailOrderNo }?.let { order ->
        val completed = order.status == EPutawayOrderStatus.COMPLETED
        val (background, textColor) = order.status.colors
        DetailBottomDrawer(
            statusBackground = background,
            statusColor = textColor,
            outlinedAction = completed,
            progress = OrderProgress("上架进度", order.completedCount, order.totalCount),
            heading = "上架单详情",
            title = order.orderNo,
            status = order.status.label,
            fields = order.displayFields + listOf(
                DisplayField("已完成数量", "${order.completedCount} 件"),
                DisplayField("待上架数量", "${order.pendingCount} 件"),
                DisplayField("总数量", "${order.totalCount} 件")
            ),
            actionText = if (completed) "关闭" else order.status.actionText,
            onAction = {
                detailOrderNo = null
                if (!completed) onStartPutawayClick(order.orderNo)
            },
            onDismiss = { detailOrderNo = null }
        )
    }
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
    onViewDetails: (String) -> Unit = {},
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
                    emptyText = PutawayListFeedback.EMPTY_ORDER,
                    loadMoreFailedText = PutawayListFeedback.LOAD_MORE_FAILED,
                    noMoreDataText = PutawayListFeedback.NO_MORE_DATA,
                    onRefresh = onRefresh,
                    onLoadMore = onLoadMore,
                    onRetryLoadMore = onRetryLoadMore,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { order ->
                    val (background, textColor) = order.status.colors
                    val completed = order.status == EPutawayOrderStatus.COMPLETED
                    OrderCard(
                        title = order.orderNo,
                        status = order.status.label,
                        statusColor = textColor,
                        statusBackground = background,
                        fields = order.displayFields,
                        progress = OrderProgress(
                            "上架进度",
                            order.completedCount,
                            order.totalCount
                        ),
                        actionText = order.status.actionText,
                        outlinedAction = completed,
                        onClick = {
                            clearFocus()
                            onViewDetails(order.orderNo)
                        },
                        onAction = {
                            clearFocus()
                            if (completed) onViewDetails(order.orderNo) else onStartPutawayClick(
                                order.orderNo
                            )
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
