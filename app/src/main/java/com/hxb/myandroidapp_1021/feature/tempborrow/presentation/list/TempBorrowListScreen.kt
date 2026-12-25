package com.hxb.myandroidapp_1021.feature.tempborrow.presentation.list

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.button.BottomButton
import com.hxb.myandroidapp_1021.core.ui.components.card.OrderCard
import com.hxb.myandroidapp_1021.core.ui.components.dialog.QueryDialog
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.OrderList
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.tab.ScanTabs
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowQueryField
import com.hxb.myandroidapp_1021.feedback.business.tempborrow.TempBorrowListFeedback

@Composable
fun TempBorrowListScreen(
    viewModel: TempBorrowListViewModel,
    onBackClick: () -> Unit,
    onSearchToolsClick: () -> Unit,
    onSelectOrder: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val back = {
        if (state.editing) viewModel.showList() else onBackClick()
    }
    BackHandler(state.editing, back)
    TempBorrowListContent(
        state = state,
        onBackClick = back,
        onNewOrder = viewModel::startNewOrder,
        onSelectOrder = onSelectOrder,
        onQueryChange = viewModel::onQueryChange,
        onTabSelected = viewModel::onTabSelected,
        onBorrowerChange = viewModel::onBorrowerChange,
        onWorkOrderChange = viewModel::onWorkOrderChange,
        onWorkshopChange = viewModel::onWorkshopChange,
        onWorkGroupChange = viewModel::onWorkGroupChange,
        onRemarkChange = viewModel::onRemarkChange,
        onQueryFieldClick = viewModel::onQueryFieldClick,
        onToggleTool = viewModel::toggleTool,
        onSaveOrder = viewModel::saveOrder,
        onSearchToolsClick = onSearchToolsClick,
        onNotificationDismiss = viewModel::dismissToast,
        onLoadMore = viewModel::loadMore,
        onRetryLoadMore = viewModel::retryLoadMore,
        onRefresh = viewModel::refresh
    )

    val queryField = state.queryField
    if (queryField != null) {
        QueryDialog(
            query = state.queryKeyword,
            options = state.queryOptions,
            searchPlaceholder = "搜索${queryField.label}",
            onQueryChange = viewModel::onQueryKeywordChange,
            onSelect = viewModel::onQueryOptionSelected,
            onDismiss = viewModel::closeQueryDialog
        )
    }
}

@Composable
private fun TempBorrowListContent(
    state: MTempBorrowListUiState,
    onBackClick: () -> Unit,
    onNewOrder: () -> Unit,
    onSelectOrder: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onTabSelected: (Int) -> Unit,
    onBorrowerChange: (String) -> Unit,
    onWorkOrderChange: (String) -> Unit,
    onWorkshopChange: (String) -> Unit,
    onWorkGroupChange: (String) -> Unit,
    onRemarkChange: (String) -> Unit,
    onQueryFieldClick: (ETempBorrowQueryField) -> Unit,
    onToggleTool: (String) -> Unit,
    onSaveOrder: () -> Unit,
    onSearchToolsClick: () -> Unit,
    onNotificationDismiss: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onRefresh: () -> Unit
) {
    val formListState = rememberLazyListState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = "临时借用",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            if (state.editing) {
                BottomButton(
                    "保存借出单",
                    onSaveOrder,
                    !state.isSubmitting
                )
            } else {
                BottomButton("新建临时借出", onNewOrder, !state.isSubmitting)
            }
        }
    ) { paddingValues ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .clipToBounds()
        ) {
            Column(Modifier.fillMaxSize()) {
                if (state.editing) {
                    OrderList(
                        orders = state.selectedTools,
                        listState = formListState,
                        emptyText = TempBorrowListFeedback.EMPTY_SELECTED_TOOLS,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        key = { it.rfid },
                        header = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Column {
                                        Text(
                                            "借用信息",
                                            Modifier
                                                .padding(horizontal = 16.dp)
                                                .padding(top = 12.dp, bottom = 6.dp),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        OutlinedInputField(
                                            state.borrower,
                                            onBorrowerChange,
                                            "借用人（必填）",
                                            enabled = !state.isSubmitting,
                                            showSearchIcon = false,
                                            onClick = {
                                                onQueryFieldClick(ETempBorrowQueryField.BORROWER)
                                            }
                                        )
                                        OutlinedInputField(
                                            state.workOrderNo,
                                            onWorkOrderChange,
                                            "工单号",
                                            enabled = !state.isSubmitting,
                                            showSearchIcon = false
                                        )
                                        OutlinedInputField(
                                            state.workshop,
                                            onWorkshopChange,
                                            "车间",
                                            enabled = !state.isSubmitting,
                                            showSearchIcon = false,
                                            onClick = {
                                                onQueryFieldClick(ETempBorrowQueryField.WORKSHOP)
                                            }
                                        )
                                        OutlinedInputField(
                                            state.workGroup,
                                            onWorkGroupChange,
                                            "工班",
                                            enabled = !state.isSubmitting,
                                            showSearchIcon = false,
                                            onClick = {
                                                onQueryFieldClick(ETempBorrowQueryField.WORK_GROUP)
                                            }
                                        )
                                        OutlinedInputField(
                                            state.remark,
                                            onRemarkChange,
                                            "备注",
                                            enabled = !state.isSubmitting,
                                            showSearchIcon = false
                                        )
                                    }
                                }
                                Button(
                                    onClick = onSearchToolsClick,
                                    enabled = !state.isSubmitting,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text("前往选择工器具")
                                }
                            }
                        }
                    ) { tool ->
                        OrderCard(
                            title = tool.description,
                            status = "已添加",
                            fields = listOf(
                                DisplayField("物资编码", tool.itemCode),
                                DisplayField("RFID 编码", tool.rfid),
                                DisplayField("存放货位", tool.location),
                                DisplayField("单位", tool.unit)
                            ),
                            actionText = "移除",
                            enabled = !state.isSubmitting,
                            onAction = { onToggleTool(tool.rfid) }
                        )
                    }
                } else {
                    Column(Modifier.fillMaxWidth()) {
                        OutlinedInputField(
                            value = state.query,
                            onValueChange = onQueryChange,
                            placeholder = "借出单号 / 工单号 / 借用人",
                            showClearButton = true
                        )
                        ScanTabs(
                            listOf("全部", "待确认", "已借出"),
                            state.selectedTab,
                            onTabSelected
                        )
                    }
                    PagedOrderList(
                        state = state.pager,
                        items = state.pager.items,
                        key = { it.orderNo },
                        emptyText = TempBorrowListFeedback.EMPTY_ORDER,
                        loadMoreFailedText = TempBorrowListFeedback.LOAD_MORE_FAILED,
                        noMoreDataText = TempBorrowListFeedback.NO_MORE_DATA,
                        onRefresh = onRefresh,
                        onLoadMore = onLoadMore,
                        onRetryLoadMore = onRetryLoadMore,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) { order ->
                        OrderCard(
                            title = order.orderNo,
                            status = order.status.label,
                            fields = listOf(
                                DisplayField("工单号", order.workOrderNo.ifBlank { "-" }),
                                DisplayField("借用人", order.borrower.ifBlank { "-" }),
                                DisplayField("借出时间", order.borrowTime.ifBlank { "-" })
                            ),
                            progress = OrderProgress("借出进度", order.borrowedCount, order.totalCount),
                            actionText = "查看单据",
                            onAction = { onSelectOrder(order.orderNo) }
                        )
                    }
                }
            }
            ToastNotification(
                message = state.pager.toastMessage,
                notificationId = state.pager.toastId,
                onDismiss = onNotificationDismiss
            )
        }
    }


}

@Preview(showBackground = true)
@Composable
private fun TempBorrowListContentPreview() {
    ToolSystemPdaProjectTheme {
        TempBorrowListContent(
            state = MTempBorrowListUiState(),
            onBackClick = {},
            onNewOrder = {},
            onSelectOrder = {},
            onQueryChange = {},
            onTabSelected = {},
            onBorrowerChange = {},
            onWorkOrderChange = {},
            onWorkshopChange = {},
            onWorkGroupChange = {},
            onRemarkChange = {},
            onQueryFieldClick = {},
            onToggleTool = {},
            onSaveOrder = {},
            onSearchToolsClick = {},
            onNotificationDismiss = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onRefresh = {}
        )
    }
}
