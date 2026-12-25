package com.hxb.myandroidapp_1021.feature.tempreturn.presentation.confirm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import com.hxb.myandroidapp_1021.core.ui.components.dialog.TempReturnInfoDialog
import com.hxb.myandroidapp_1021.core.ui.components.list.OrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.enums.ETempReturnDetailStatus
import com.hxb.myandroidapp_1021.feedback.business.tempreturn.TempReturnConfirmFeedback

@Composable
fun TempReturnConfirmScreen(
    onSubmitted: () -> Unit,
    viewModel: TempReturnConfirmViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TempReturnConfirmContent(
        state = state,
        onBackClick = onBackClick,
        onHomeClick = onHomeClick,
        onOpenInfoDialog = viewModel::openInfoDialog,
        onConfirmLine = { lineNo ->
            viewModel.confirmLine(lineNo, onSubmitted)
        },
        onNotificationDismiss = viewModel::dismissNotification
    )
    if (state.infoDialogVisible) {
        TempReturnInfoDialog(
            returner = state.draftReturner,
            workOrderNo = state.draftWorkOrderNo,
            returnLocation = state.draftReturnLocation,
            remark = state.draftRemark,
            error = state.infoError,
            onReturnerChange = viewModel::onDraftReturnerChange,
            onWorkOrderNoChange = viewModel::onDraftWorkOrderNoChange,
            onReturnLocationChange = viewModel::onDraftReturnLocationChange,
            onRemarkChange = viewModel::onDraftRemarkChange,
            onConfirm = viewModel::confirmInfo,
            onDismiss = viewModel::dismissInfoDialog
        )
    }
}

@Composable
private fun TempReturnConfirmContent(
    state: MTempReturnConfirmUiState,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onOpenInfoDialog: () -> Unit,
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
                title = "确认归还",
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
                        TempReturnConfirmFeedback.LOAD_FAILED,
                        Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    OrderList(
                        orders = order.details,
                        listState = listState,
                        emptyText = TempReturnConfirmFeedback.EMPTY_TOOL_DETAIL,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        key = { it.lineNo },
                        header = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OrderCard(
                                    title = order.orderNo,
                                    status = order.status.label,
                                    fields = listOf(
                                        DisplayField(
                                            "来源借出单号",
                                            order.borrowOrderNo.ifBlank { "-" }
                                        ),
                                        DisplayField("工单号", state.workOrderNo.ifBlank { "-" }),
                                        DisplayField("车间", order.workshop.ifBlank { "-" }),
                                        DisplayField("工班", order.workGroup.ifBlank { "-" }),
                                        DisplayField("借用人", order.borrower.ifBlank { "-" }),
                                        DisplayField("归还人", state.returner.ifBlank { "-" }),
                                        DisplayField(
                                            "归还库位",
                                            state.returnLocation.ifBlank { "-" }
                                        ),
                                        DisplayField("归还时间", order.returnTime.ifBlank { "-" }),
                                        DisplayField("备注", state.remark.ifBlank { "-" }),
                                        DisplayField("创建人", order.createdBy),
                                        DisplayField("创建时间", order.createdAt)
                                    ),
                                    progress = OrderProgress(
                                        "归还进度",
                                        order.returnedCount,
                                        order.totalCount
                                    )
                                )
                                Button(
                                    onClick = onOpenInfoDialog,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text("登记归还信息")
                                }
                            }
                        }
                    ) { line ->
                        OrderCard(
                            title = line.description,
                            status = line.status.label,
                            fields = listOf(
                                DisplayField("行号", line.lineNo.toString()),
                                DisplayField("物资编码", line.itemCode),
                                DisplayField("RFID 编码", line.rfid),
                                DisplayField("单位", line.unit)
                            ),
                            actionText = if (line.status == ETempReturnDetailStatus.RETURNED) {
                                null
                            } else {
                                "确认归还"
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
private fun TempReturnConfirmContentPreview() {
    ToolSystemPdaProjectTheme {
        TempReturnConfirmContent(
            state = MTempReturnConfirmUiState(),
            onBackClick = {},
            onHomeClick = {},
            onOpenInfoDialog = {},
            onConfirmLine = {},
            onNotificationDismiss = {}
        )
    }
}
