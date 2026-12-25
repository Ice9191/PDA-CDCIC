package com.hxb.myandroidapp_1021.feature.putaway.presentation.confirm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.components.bar.OrderFilterRow
import com.hxb.myandroidapp_1021.core.ui.components.bar.PutawayScanHeader
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.card.PutawayDetailCard
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.row.PutawayDetailLine
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayScanStatus
import com.hxb.myandroidapp_1021.feedback.business.putaway.PutawayConfirmFeedback

private val EPutawayScanStatus.colors
    get() = when (this) {
        EPutawayScanStatus.PENDING -> AppColors.PrimaryContainer to AppColors.Primary
        EPutawayScanStatus.SCANNED -> AppColors.InspectionBackground to AppColors.InspectionText
        EPutawayScanStatus.COMPLETED -> AppColors.ReadBackground to AppColors.ReadText
    }

@Composable
fun PutawayConfirmScreen(
    onSubmitted: () -> Unit,
    viewModel: PutawayConfirmViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onScanConfigClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.hasSubmitted) {
        if (uiState.hasSubmitted) onSubmitted()
    }
    LifecycleResumeEffect(viewModel) {
        viewModel.startScanKeyListener()
        onPauseOrDispose { viewModel.stopScanKeyListener() }
    }
    PutawayConfirmContent(
        uiState = uiState,
        onScanQueryChange = viewModel::onScanQueryChange,
        onSelectDetail = viewModel::selectDetail,
        onFilterChange = viewModel::onFilterChange,
        onRetryLoad = viewModel::retryLoadDetails,
        onNotificationDismiss = viewModel::onNotificationDismiss,
        onBackClick = onBackClick,
        onHomeClick = onHomeClick,
        onScanConfigClick = onScanConfigClick
    )

    uiState.selectedDetail?.let { detail ->
        val status = with(uiState) { detail.scanStatus }
        val (background, color) = status.colors
        FilterDrawer(
            error = null,
            onConfirm = { viewModel.selectDetail(null) },
            onDismiss = { viewModel.selectDetail(null) },
            title = "明细详情",
            confirmText = "关闭",
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            actionPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PutawayDetailLine("上架单号", detail.orderNo)
                    PutawayDetailLine("入库行号", detail.inboundLineNo)
                    PutawayDetailLine("上架行号", detail.lineNo)
                    PutawayDetailLine("物资描述", detail.description)
                    PutawayDetailLine("物资编码", detail.itemCode)
                    PutawayDetailLine("RFID", detail.rfid)
                    PutawayDetailLine("明细状态", status.label, color, background)
                    PutawayDetailLine("批次号", detail.batchNo)
                    PutawayDetailLine("单位", detail.unit)
                    PutawayDetailLine("仓库", detail.warehouse)
                }
            }
        )
    }
}

@Composable
private fun PutawayConfirmContent(
    uiState: MPutawayConfirmUiState,
    onScanQueryChange: (String) -> Unit,
    onSelectDetail: (String) -> Unit,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onFilterChange: (EPutawayScanStatus?) -> Unit = {},
    onRetryLoad: () -> Unit = {},
    onNotificationDismiss: () -> Unit = {},
    onScanConfigClick: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = "扫描上架",
                onBackClick = onBackClick,
                onHomeClick = onHomeClick,
                onScanConfigClick = onScanConfigClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                PutawayScanHeader(
                    query = uiState.scanQuery,
                    onQueryChange = onScanQueryChange,
                    readingRfid = uiState.readingRfid,
                    readingLocation = uiState.readingLocation
                )
                val visibleDetails = uiState.visibleDetails
                if (!uiState.isLoading && uiState.loadError == null) {
                    val counts = uiState.statusCounts
                    val statuses = EPutawayScanStatus.entries
                    OrderFilterRow(
                        filterOptions = listOf("全部") + statuses.map { it.label },
                        selectedFilterIndex = uiState.filter?.let { it.ordinal + 1 } ?: 0,
                        optionCounts = listOf(counts.values.sum()) + statuses.map {
                            counts[it] ?: 0
                        },
                        countText = "共 ${visibleDetails.size} 条",
                        onFilterChange = { index ->
                            focusManager.clearFocus()
                            onFilterChange(statuses.getOrNull(index - 1))
                        }
                    )
                }
                when {
                    uiState.isLoading -> Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }

                    uiState.loadError != null -> Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = onRetryLoad,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text("重试")
                        }
                    }

                    visibleDetails.isEmpty() -> Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            PutawayConfirmFeedback.EMPTY_DETAIL,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(visibleDetails, key = { it.lineNo }) { detail ->
                            val status = with(uiState) { detail.scanStatus }
                            val (background, color) = status.colors
                            PutawayDetailCard(
                                description = detail.description,
                                rfid = detail.rfid,
                                itemCode = detail.itemCode,
                                status = status.label,
                                statusColor = color,
                                statusBackground = background,
                                containerColor = when (status) {
                                    EPutawayScanStatus.PENDING -> MaterialTheme.colorScheme.surface
                                    EPutawayScanStatus.SCANNED -> Color(0xFFFCF7F0)
                                    EPutawayScanStatus.COMPLETED -> Color(0xFFECF4EE)
                                },
                                borderColor = when (status) {
                                    EPutawayScanStatus.PENDING -> MaterialTheme.colorScheme.outlineVariant
                                    EPutawayScanStatus.SCANNED -> color.copy(alpha = 0.38f)
                                    EPutawayScanStatus.COMPLETED -> color.copy(alpha = 0.35f)
                                },
                                warehouse = detail.warehouse,
                                onClick = {
                                    focusManager.clearFocus()
                                    onSelectDetail(detail.lineNo)
                                }
                            )
                        }
                    }
                }
            }
            ToastNotification(
                message = uiState.notificationMessage,
                notificationId = uiState.notificationId,
                onDismiss = onNotificationDismiss,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PutawayConfirmContentPreview() {
    ToolSystemPdaProjectTheme {
        PutawayConfirmContent(
            uiState = MPutawayConfirmUiState(isLoading = false),
            onScanQueryChange = {},
            onSelectDetail = {},
            onBackClick = {}
        )
    }
}
