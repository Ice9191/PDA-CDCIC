package com.hxb.myandroidapp_1021.feature.returns.presentation.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.bar.OrderFilterRow
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.card.OrderCard
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.returns.domain.enums.EReturnFilter
import com.hxb.myandroidapp_1021.feedback.business.returns.ReturnListFeedback

@Composable
fun ReturnListScreen(
    viewModel: ReturnListViewModel,
    onBackClick: () -> Unit,
    onSelectOrder: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ReturnListContent(
        state = state,
        onBackClick = onBackClick,
        onSelectOrder = onSelectOrder,
        onQueryChange = viewModel::onQueryChange,
        onFilterChange = viewModel::onFilterChange,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onRetryLoadMore = viewModel::retryLoadMore,
        onDismissToast = viewModel::dismissToast
    )
}

@Composable
private fun ReturnListContent(
    state: MReturnListUiState,
    onBackClick: () -> Unit,
    onSelectOrder: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onFilterChange: (EReturnFilter) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onDismissToast: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = "归还上架", onBackClick = onBackClick) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize()) {
                OutlinedInputField(
                    value = state.searchQuery,
                    onValueChange = onQueryChange,
                    placeholder = "上架单号 / 归还单号",
                    showClearButton = true
                )
                OrderFilterRow(
                    filterOptions = EReturnFilter.entries.map { it.label },
                    selectedFilterIndex = state.selectedFilter.ordinal,
                    onFilterChange = { onFilterChange(EReturnFilter.entries[it]) },
                    countText = "已显示 ${state.pager.total} 条"
                )
                PagedOrderList(
                    state = state.pager,
                    items = state.pager.items,
                    key = { it.orderNo },
                    emptyText = ReturnListFeedback.EMPTY_ORDER,
                    loadMoreFailedText = ReturnListFeedback.LOAD_MORE_FAILED,
                    noMoreDataText = ReturnListFeedback.NO_MORE_DATA,
                    onRefresh = onRefresh,
                    onLoadMore = onLoadMore,
                    onRetryLoadMore = onRetryLoadMore,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) { order ->
                    OrderCard(
                        title = order.orderNo,
                        status = order.status.label,
                        fields = listOf(
                            DisplayField("归还单号", order.returnOrderNo.ifBlank { "-" }),
                            DisplayField("工单号", order.workOrderNo.ifBlank { "-" }),
                            DisplayField("单据状态", order.status.label.ifBlank { "-" }),
                            DisplayField("上架人", order.putawayBy.ifBlank { "-" }),
                            DisplayField("上架时间", order.putawayAt.ifBlank { "-" }),
                            DisplayField("货位", order.location.ifBlank { "-" })
                        ),
                        progress = OrderProgress("上架进度", order.putawayCount, order.totalCount),
                        actionText = "开始上架",
                        enabled = order.pendingCount > 0,
                        onAction = { onSelectOrder(order.orderNo) }
                    )
                }
            }
            ToastNotification(
                message = state.pager.toastMessage,
                notificationId = state.pager.toastId,
                onDismiss = onDismissToast
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReturnListContentPreview() {
    ToolSystemPdaProjectTheme {
        ReturnListContent(MReturnListUiState(), {}, {}, {}, {}, {}, {}, {}, {})
    }
}
