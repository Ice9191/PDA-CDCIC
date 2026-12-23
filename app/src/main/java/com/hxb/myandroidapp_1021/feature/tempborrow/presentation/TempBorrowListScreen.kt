package com.hxb.myandroidapp_1021.feature.tempborrow.presentation

import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.components.button.BottomButton
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.OrderList
import com.hxb.myandroidapp_1021.core.ui.common.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.refresh.PullToRefresh
import com.hxb.myandroidapp_1021.core.ui.components.dialog.QueryDialog
import com.hxb.myandroidapp_1021.core.ui.components.tab.ScanTabs
import com.hxb.myandroidapp_1021.core.ui.components.card.OrderCard
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar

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
        onQueryKeywordChange = viewModel::onQueryKeywordChange,
        onQueryOptionSelected = viewModel::onQueryOptionSelected,
        onCloseQueryDialog = viewModel::closeQueryDialog,
        onToggleTool = viewModel::toggleTool,
        onSaveOrder = viewModel::saveOrder,
        onSearchToolsClick = onSearchToolsClick,
        onNotificationDismiss = viewModel::dismissNotification,
        onRefresh = viewModel::refresh
    )
}

@Composable
fun TempBorrowListContent(
    state: TempBorrowListUiState,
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
    onQueryFieldClick: (TempBorrowQueryField) -> Unit,
    onQueryKeywordChange: (String) -> Unit,
    onQueryOptionSelected: (String) -> Unit,
    onCloseQueryDialog: () -> Unit,
    onToggleTool: (String) -> Unit,
    onSaveOrder: () -> Unit,
    onSearchToolsClick: () -> Unit,
    onNotificationDismiss: () -> Unit,
    onRefresh: () -> Unit
) {
    val listState = rememberLazyListState()
    val formListState = rememberLazyListState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                // 原标题“临时借出”与《工器具库系统文档v2》“1.1 功能清单”中“临时借用”命名不一致，按确认改为“临时借用”。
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
                BottomButton("新建临时借出", onNewOrder)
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
                        emptyText = "暂无已添加的工器具",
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
                                            showSearchIcon = false,
                                            onClick = {
                                                onQueryFieldClick(TempBorrowQueryField.BORROWER)
                                            }
                                        )
                                        OutlinedInputField(
                                            state.workOrderNo,
                                            onWorkOrderChange,
                                            "工单号",
                                            showSearchIcon = false
                                        )
                                        OutlinedInputField(
                                            state.workshop,
                                            onWorkshopChange,
                                            "车间",
                                            showSearchIcon = false,
                                            onClick = {
                                                onQueryFieldClick(TempBorrowQueryField.WORKSHOP)
                                            }
                                        )
                                        OutlinedInputField(
                                            state.workGroup,
                                            onWorkGroupChange,
                                            "工班",
                                            showSearchIcon = false,
                                            onClick = {
                                                onQueryFieldClick(TempBorrowQueryField.WORK_GROUP)
                                            }
                                        )
                                        OutlinedInputField(
                                            state.remark,
                                            onRemarkChange,
                                            "备注",
                                            showSearchIcon = false
                                        )
                                    }
                                }
                                Button(
                                    onClick = onSearchToolsClick,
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
                    PullToRefresh(
                        isRefreshing = state.isRefreshing,
                        hasLoaded = state.hasLoaded,
                        onRefresh = onRefresh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { refreshHeader ->
                        OrderList(
                            orders = if (state.hasLoaded) state.visibleOrders else emptyList(),
                            listState = listState,
                            emptyText = "",
                            modifier = Modifier.fillMaxSize(),
                            key = { it.orderNo },
                            header = refreshHeader
                        ) { current ->
                            Box(Modifier.padding(bottom = 8.dp)) {
                                OrderCard(
                                    title = current.orderNo,
                                    status = current.status.label,
                                    fields = listOf(
                                        DisplayField("工单号", current.workOrderNo),
                                        DisplayField("借用人", current.borrower),
                                        DisplayField("借出时间", current.borrowTime.ifBlank { "-" })
                                    ),
                                    progress = OrderProgress(
                                        "借出进度",
                                        current.borrowedCount,
                                        current.totalCount
                                    ),
                                    actionText = "查看单据",
                                    onAction = { onSelectOrder(current.orderNo) }
                                )
                            }
                        }
                    }
                }
            }
            ToastNotification(
                message = state.notificationMessage,
                notificationId = state.notificationId,
                onDismiss = onNotificationDismiss
            )
        }
    }

    val queryField = state.queryField
    if (queryField != null) {
        QueryDialog(
            query = state.queryKeyword,
            options = state.queryOptions,
            searchPlaceholder = "搜索${queryField.label}",
            onQueryChange = onQueryKeywordChange,
            onSelect = onQueryOptionSelected,
            onDismiss = onCloseQueryDialog
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TempBorrowListContentPreview() {
    ToolSystemPdaProjectTheme {
        TempBorrowListContent(
            state = TempBorrowListUiState(),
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
            onQueryKeywordChange = {},
            onQueryOptionSelected = {},
            onCloseQueryDialog = {},
            onToggleTool = {},
            onSaveOrder = {},
            onSearchToolsClick = {},
            onNotificationDismiss = {},
            onRefresh = {}
        )
    }
}
