package com.hxb.myandroidapp_1021.feature.otherpicking.presentation.list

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
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingSourceType
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingStatus
import com.hxb.myandroidapp_1021.feedback.business.otherpicking.OtherPickingListFeedback

@Composable
fun OtherPickingListScreen(
    viewModel: OtherPickingListViewModel,
    onBackClick: () -> Unit,
    onSelectOrder: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OtherPickingListContent(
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
                options = EOtherPickingSourceType.entries,
                selected = filter.sourceType,
                onSelect = { viewModel.onFilterChange(filter.copy(sourceType = it)) },
                label = { it.label },
                placeholder = "全部来源",
                allLabel = "全部来源",
                contentDescription = "Show source types"
            )
            Text("单据状态", fontSize = 13.sp)
            DropdownSelection(
                options = EOtherPickingStatus.entries,
                selected = filter.status,
                onSelect = { viewModel.onFilterChange(filter.copy(status = it)) },
                label = { it.label },
                placeholder = "全部状态",
                allLabel = "全部状态",
                contentDescription = "Show picking statuses"
            )
        }
    }
}

@Composable
private fun OtherPickingListContent(
    state: MOtherPickingListUiState,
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
        topBar = { TopAppBar(title = "其他拣选", onBackClick = onBackClick) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize()) {
                OutlinedInputField(
                    value = state.searchQuery,
                    onValueChange = onQueryChange,
                    placeholder = "拣选单号 / 上游单号",
                    showClearButton = true
                )
                FilterCountBar(count = state.pager.total, onFilterClick = onShowFilters)
                PagedOrderList(
                    state = state.pager,
                    items = state.pager.items,
                    key = { it.pickingOrderNo },
                    emptyText = OtherPickingListFeedback.EMPTY_ORDER,
                    loadMoreFailedText = OtherPickingListFeedback.LOAD_MORE_FAILED,
                    noMoreDataText = OtherPickingListFeedback.NO_MORE_DATA,
                    onRefresh = onRefresh,
                    onLoadMore = onLoadMore,
                    onRetryLoadMore = onRetryLoadMore,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) { order ->
                    OrderCard(
                        title = order.pickingOrderNo,
                        status = order.status.label,
                        fields = listOf(
                            DisplayField("上游类型", order.upstreamType.label.ifBlank { "-" }),
                            DisplayField("上游单号", order.upstreamNo.ifBlank { "-" }),
                            DisplayField("车间 / 工班", listOf(order.workshop, order.workGroup)
                                .filter { it.isNotBlank() }.joinToString(" / ").ifBlank { "-" }),
                            DisplayField("计划日期", order.plannedDate.ifBlank { "-" })
                        ),
                        progress = OrderProgress("拣选进度", order.completedCount, order.totalCount),
                        actionText = "开始拣选",
                        enabled = !order.closed && order.pendingCount > 0,
                        onAction = { onSelectOrder(order.pickingOrderNo) }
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
private fun OtherPickingListContentPreview() {
    ToolSystemPdaProjectTheme {
        OtherPickingListContent(MOtherPickingListUiState(), {}, {}, {}, {}, {}, {}, {}, {})
    }
}
