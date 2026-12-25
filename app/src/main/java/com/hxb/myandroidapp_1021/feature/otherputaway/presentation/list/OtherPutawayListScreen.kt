package com.hxb.myandroidapp_1021.feature.otherputaway.presentation.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.bar.FilterCountBar
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.card.OrderCard
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.core.ui.components.input.DropdownSelection
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawaySourceType
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawayStatus
import com.hxb.myandroidapp_1021.feedback.business.otherputaway.OtherPutawayListFeedback

@Composable
fun OtherPutawayListScreen(
    viewModel: OtherPutawayListViewModel,
    onBackClick: () -> Unit,
    onSelectOrder: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OtherPutawayListContent(
        state = state,
        onBackClick = onBackClick,
        onSelectOrder = onSelectOrder,
        onQueryChange = viewModel::onQueryChange,
        onShowFilters = viewModel::showFilters,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onRetryLoadMore = viewModel::retryLoadMore,
        onDismissToast = viewModel::dismissToast
    )
    if (state.showFilters) {
        val filter = state.draftFilter
        FilterDrawer(
            error = null,
            onReset = viewModel::resetFilters,
            onConfirm = viewModel::applyFilters,
            onDismiss = viewModel::dismissFilters
        ) {
            Text("上游类型", fontSize = 13.sp)
            DropdownSelection(
                options = EOtherPutawaySourceType.entries,
                selected = filter.upstreamType,
                onSelect = { viewModel.onFilterChange(filter.copy(upstreamType = it)) },
                label = { it.label },
                placeholder = "全部来源",
                allLabel = "全部来源",
                contentDescription = "Show upstream types"
            )
            Text("单据状态", fontSize = 13.sp)
            DropdownSelection(
                options = EOtherPutawayStatus.entries,
                selected = filter.status,
                onSelect = { viewModel.onFilterChange(filter.copy(status = it)) },
                label = { it.label },
                placeholder = "全部状态",
                allLabel = "全部状态",
                contentDescription = "Show putaway statuses"
            )
        }
    }
}

@Composable
private fun OtherPutawayListContent(
    state: MOtherPutawayListUiState,
    onBackClick: () -> Unit,
    onSelectOrder: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onShowFilters: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onDismissToast: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = "其他上架", onBackClick = onBackClick) }
    ) { padding ->
        Box(Modifier
            .fillMaxSize()
            .padding(padding)) {
            Column(Modifier.fillMaxSize()) {
                OutlinedInputField(
                    value = state.searchQuery,
                    onValueChange = onQueryChange,
                    placeholder = "上架单号 / 上游单号",
                    showClearButton = true
                )
                FilterCountBar(count = state.pager.total, onFilterClick = onShowFilters)
                PagedOrderList(
                    state = state.pager,
                    items = state.pager.items,
                    key = { it.putawayOrderNo },
                    emptyText = OtherPutawayListFeedback.EMPTY_ORDER,
                    loadMoreFailedText = OtherPutawayListFeedback.LOAD_MORE_FAILED,
                    noMoreDataText = OtherPutawayListFeedback.NO_MORE_DATA,
                    onRefresh = onRefresh,
                    onLoadMore = onLoadMore,
                    onRetryLoadMore = onRetryLoadMore,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { order ->
                    OrderCard(
                        title = order.putawayOrderNo,
                        status = order.status.label,
                        fields = listOf(
                            DisplayField("上游类型", order.upstreamType.label.ifBlank { "-" }),
                            DisplayField("上游单号", order.upstreamNo.ifBlank { "-" }),
                            DisplayField("创建时间", order.createdAt.ifBlank { "-" })
                        ),
                        progress = OrderProgress(
                            "上架进度",
                            order.completedCount,
                            order.totalCount
                        ),
                        actionText = "开始上架",
                        enabled = !order.closed && order.pendingCount > 0,
                        onAction = { onSelectOrder(order.putawayOrderNo) }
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
private fun OtherPutawayListContentPreview() {
    ToolSystemPdaProjectTheme {
        OtherPutawayListContent(MOtherPutawayListUiState(), {}, {}, {}, {}, {}, {}, {}, {})
    }
}
