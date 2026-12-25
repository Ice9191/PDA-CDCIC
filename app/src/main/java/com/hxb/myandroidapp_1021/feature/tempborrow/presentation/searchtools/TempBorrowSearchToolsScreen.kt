package com.hxb.myandroidapp_1021.feature.tempborrow.presentation.searchtools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.card.OrderCard
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.OrderList
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.list.TempBorrowListViewModel
import com.hxb.myandroidapp_1021.feedback.business.tempborrow.TempBorrowSearchToolsFeedback

@Composable
fun TempBorrowSearchToolsScreen(
    draft: TempBorrowListViewModel,
    viewModel: TempBorrowSearchToolsViewModel,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form by draft.uiState.collectAsStateWithLifecycle()
    TempBorrowSearchToolsContent(
        state = state.copy(inventory = form.inventory, selectedRfids = form.selectedRfids),
        onBackClick = onBackClick,
        onHomeClick = onHomeClick,
        onToolQueryChange = viewModel::onToolQueryChange,
        onToggleTool = draft::toggleTool
    )
}

@Composable
private fun TempBorrowSearchToolsContent(
    state: MTempBorrowSearchToolsUiState,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onToolQueryChange: (String) -> Unit,
    onToggleTool: (String) -> Unit
) {
    val listState = rememberLazyListState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = "工器具检索选择",
                onBackClick = onBackClick,
                onHomeClick = onHomeClick
            )
        }
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            OutlinedInputField(
                value = state.toolQuery,
                onValueChange = onToolQueryChange,
                placeholder = "工具编码 / 名称 / 标签 ID",
                showClearButton = true
            )
            OrderList(
                orders = state.visibleInventory,
                listState = listState,
                emptyText = if (state.toolQuery.isBlank()) "" else TempBorrowSearchToolsFeedback.NO_MATCHING_INVENTORY,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                key = { it.rfid }
            ) { tool ->
                val selected = tool.rfid in state.selectedRfids
                OrderCard(
                    title = tool.description,
                    status = if (selected) "已添加" else "在库",
                    fields = listOf(
                        DisplayField("物资编码", tool.itemCode),
                        DisplayField("RFID 编码", tool.rfid),
                        DisplayField("存放货位", tool.location),
                        DisplayField("单位", tool.unit)
                    ),
                    actionText = if (selected) "移除" else "添加器具",
                    onAction = { onToggleTool(tool.rfid) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TempBorrowSearchToolsContentPreview() {
    ToolSystemPdaProjectTheme {
        TempBorrowSearchToolsContent(MTempBorrowSearchToolsUiState(), {}, {}, {}, {})
    }
}
