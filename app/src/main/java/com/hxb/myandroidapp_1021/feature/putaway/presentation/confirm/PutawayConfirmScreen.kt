package com.hxb.myandroidapp_1021.feature.putaway.presentation.confirm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.card.PutawayDetailCard
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.row.PutawayDetailLine
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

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
        onRetryLoad = viewModel::retryLoadDetails,
        onNotificationDismiss = viewModel::onNotificationDismiss,
        onBackClick = onBackClick,
        onHomeClick = onHomeClick,
        onScanConfigClick = onScanConfigClick
    )

    uiState.selectedDetail?.let { detail ->
        FilterDrawer(
            error = null,
            onConfirm = { viewModel.selectDetail(null) },
            onDismiss = { viewModel.selectDetail(null) },
            title = "明细详情",
            confirmText = "关闭",
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 8.dp,
                end = 16.dp,
                bottom = 16.dp
            ),
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PutawayDetailLine("上架单号", detail.orderNo)
                    PutawayDetailLine("入库行号", detail.inboundLineNo)
                    PutawayDetailLine("上架行号", detail.lineNo)
                    PutawayDetailLine("物资描述", detail.description)
                    PutawayDetailLine("物资编码", detail.itemCode)
                    PutawayDetailLine("RFID", detail.rfid)
                    PutawayDetailLine("明细状态", detail.status.label)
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
                OutlinedInputField(
                    value = uiState.scanQuery,
                    onValueChange = onScanQueryChange,
                    placeholder = "单号 / 物资 RFID / 仓库",
                    trailingIcon = {
                        val iconColor = if (uiState.isScanning) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Box(
                            modifier = Modifier.size(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.isScanning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(30.dp),
                                    color = iconColor,
                                    strokeWidth = 2.dp
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.QrCodeScanner,
                                contentDescription = if (uiState.isScanning) "Scanning RFID" else "RFID scanner",
                                tint = iconColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
                val visibleDetails = uiState.visibleDetails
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
                        Text("暂无匹配明细", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(visibleDetails, key = { it.lineNo }) { detail ->
                            PutawayDetailCard(
                                description = detail.description,
                                rfid = detail.rfid,
                                itemCode = detail.itemCode,
                                status = detail.status.label,
                                warehouse = detail.warehouse,
                                isScanned = detail.rfid in uiState.scannedRfids,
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
