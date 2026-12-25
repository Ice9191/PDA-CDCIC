package com.hxb.myandroidapp_1021.feature.tempreturn.presentation.list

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
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.card.OrderCard
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.tab.ScanTabs
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feedback.business.tempreturn.TempReturnListFeedback

@Composable
fun TempReturnListScreen(
    viewModel: TempReturnListViewModel,
    onBackClick: () -> Unit,
    onSelectOrder: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TempReturnListContent(
        state = state,
        onBackClick = onBackClick,
        onSelectOrder = onSelectOrder,
        onQueryChange = viewModel::onQueryChange,
        onTabSelected = viewModel::onTabSelected,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onRetryLoadMore = viewModel::retryLoadMore,
        onDismissToast = viewModel::dismissToast
    )
}

@Composable
private fun TempReturnListContent(
    state: MTempReturnListUiState,
    onBackClick: () -> Unit,
    onSelectOrder: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onTabSelected: (Int) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onDismissToast: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = "临时归还", onBackClick = onBackClick) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize()) {
                OutlinedInputField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    placeholder = "借出单号 / 工单号 / 借用人",
                    showClearButton = true
                )
                ScanTabs(listOf("全部", "待确认", "已归还"), state.selectedTab, onTabSelected)
                PagedOrderList(
                    state = state.pager,
                    items = state.pager.items,
                    key = { it.orderNo },
                    emptyText = TempReturnListFeedback.EMPTY_ORDER,
                    loadMoreFailedText = TempReturnListFeedback.LOAD_MORE_FAILED,
                    noMoreDataText = TempReturnListFeedback.NO_MORE_DATA,
                    onRefresh = onRefresh,
                    onLoadMore = onLoadMore,
                    onRetryLoadMore = onRetryLoadMore,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) { order ->
                    OrderCard(
                        title = order.orderNo,
                        status = order.status.label,
                        fields = listOf(
                            DisplayField("来源借出单号", order.borrowOrderNo.ifBlank { "-" }),
                            DisplayField("工单号", order.workOrderNo.ifBlank { "-" }),
                            DisplayField("车间", order.workshop.ifBlank { "-" }),
                            DisplayField("工班", order.workGroup.ifBlank { "-" }),
                            DisplayField("借用人", order.borrower.ifBlank { "-" }),
                            DisplayField("归还人", order.returner.ifBlank { "-" }),
                            DisplayField("归还时间", order.returnTime.ifBlank { "-" })
                        ),
                        progress = OrderProgress("归还进度", order.returnedCount, order.totalCount),
                        actionText = "查看单据",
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
private fun TempReturnListContentPreview() {
    ToolSystemPdaProjectTheme {
        TempReturnListContent(MTempReturnListUiState(), {}, {}, {}, {}, {}, {}, {}, {})
    }
}
