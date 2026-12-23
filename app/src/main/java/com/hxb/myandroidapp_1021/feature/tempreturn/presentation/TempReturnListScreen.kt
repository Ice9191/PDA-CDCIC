package com.hxb.myandroidapp_1021.feature.tempreturn.presentation

import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.OrderList
import com.hxb.myandroidapp_1021.core.ui.common.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.refresh.PullToRefresh
import com.hxb.myandroidapp_1021.core.ui.components.tab.ScanTabs
import com.hxb.myandroidapp_1021.core.ui.components.card.OrderCard
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar

/**
 * 临时归还列表页：只展示由临时借出自动生成的归还单，不提供新建入口。
 */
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
        onRefresh = viewModel::refresh
    )
}

@Composable
fun TempReturnListContent(
    state: TempReturnListUiState,
    onBackClick: () -> Unit,
    onSelectOrder: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onTabSelected: (Int) -> Unit,
    onRefresh: () -> Unit
) {
    val listState = rememberLazyListState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = "临时归还",
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .clipToBounds()
        ) {
            OutlinedInputField(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = "借出单号 / 工单号 / 借用人",
                showClearButton = true
            )
            ScanTabs(
                listOf("全部", "待确认", "已归还"),
                state.selectedTab,
                onTabSelected
            )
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
                                DisplayField("来源借出单号", current.borrowOrderNo.ifBlank { "-" }),
                                DisplayField("工单号", current.workOrderNo.ifBlank { "-" }),
                                DisplayField("车间", current.workshop.ifBlank { "-" }),
                                DisplayField("工班", current.workGroup.ifBlank { "-" }),
                                DisplayField("借用人", current.borrower.ifBlank { "-" }),
                                DisplayField("归还人", current.returner.ifBlank { "-" }),
                                DisplayField("归还时间", current.returnTime.ifBlank { "-" })
                            ),
                            progress = OrderProgress(
                                "归还进度",
                                current.returnedCount,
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
}

@Preview(showBackground = true)
@Composable
private fun TempReturnListContentPreview() {
    ToolSystemPdaProjectTheme {
        TempReturnListContent(
            state = TempReturnListUiState(),
            onBackClick = {},
            onSelectOrder = {},
            onQueryChange = {},
            onTabSelected = {},
            onRefresh = {}
        )
    }
}
