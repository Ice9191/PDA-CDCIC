package com.hxb.myandroidapp_1021.feature.tempborrow.presentation.confirm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.card.OrderCard
import com.hxb.myandroidapp_1021.core.ui.components.list.OrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowDetailStatus
import com.hxb.myandroidapp_1021.feedback.business.tempborrow.TempBorrowConfirmFeedback

@Composable
fun TempBorrowConfirmScreen(
    onSubmitted: () -> Unit,
    viewModel: TempBorrowConfirmViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TempBorrowConfirmContent(
        state = state,
        onBackClick = onBackClick,
        onHomeClick = onHomeClick,
        onConfirmLine = { lineNo ->
            viewModel.confirmLine(lineNo, onSubmitted)
        },
        onNotificationDismiss = viewModel::dismissNotification
    )
}

@Composable
private fun TempBorrowConfirmContent(
    state: MTempBorrowConfirmUiState,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onConfirmLine: (Int) -> Unit,
    onNotificationDismiss: () -> Unit
) {
    val order = state.order
    val listState = rememberLazyListState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = "确认借出",
                onBackClick = onBackClick,
                onHomeClick = onHomeClick
            )
        }
    ) { paddingValues ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .clipToBounds()
        ) {
            Column(Modifier.fillMaxSize()) {
                if (state.isLoading) {
                    CircularProgressIndicator(Modifier.padding(16.dp))
                } else if (order == null) {
                    Text(
                        TempBorrowConfirmFeedback.LOAD_FAILED,
                        Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    OrderList(
                        orders = order.details,
                        listState = listState,
                        emptyText = TempBorrowConfirmFeedback.EMPTY_TOOL_DETAIL,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        key = { it.lineNo },
                        header = {
                            OrderCard(
                                title = order.orderNo,
                                status = order.status.label,
                                fields = listOf(
                                    DisplayField("工单号", order.workOrderNo),
                                    DisplayField("借用人", order.borrower),
                                    DisplayField("车间", order.workshop),
                                    DisplayField("工班", order.workGroup),
                                    DisplayField("借出时间", order.borrowTime.ifBlank { "-" }),
                                    DisplayField("备注", order.remark.ifBlank { "-" }),
                                    DisplayField("创建人", order.createdBy),
                                    DisplayField("创建时间", order.createdAt)
                                ),
                                progress = OrderProgress(
                                    "借出进度",
                                    order.borrowedCount,
                                    order.totalCount
                                )
                            )
                        }
                    ) { line ->
                        OrderCard(
                            title = line.description,
                            status = when {
                                line.status == ETempBorrowDetailStatus.BORROWED -> line.status.label
                                line.picked -> "已拣选 · 待确认借出"
                                else -> line.status.label
                            },
                            fields = listOf(
                                DisplayField("行号", line.lineNo.toString()),
                                DisplayField("物资编码", line.itemCode),
                                DisplayField("RFID 编码", line.rfid),
                                DisplayField("单位", line.unit)
                            ),
                            actionText = if (line.status == ETempBorrowDetailStatus.BORROWED) {
                                null
                            } else {
                                "确认借出"
                            },
                            enabled = !state.isSubmitting,
                            onAction = { onConfirmLine(line.lineNo) }
                        )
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
}

@Preview(showBackground = true)
@Composable
private fun TempBorrowConfirmContentPreview() {
    ToolSystemPdaProjectTheme {
        TempBorrowConfirmContent(
            state = MTempBorrowConfirmUiState(),
            onBackClick = {},
            onHomeClick = {},
            onConfirmLine = {},
            onNotificationDismiss = {}
        )
    }
}
