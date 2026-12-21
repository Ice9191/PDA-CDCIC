package com.hxb.myandroidapp_1021.feature.picking.presentation.scan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.common.DisplayField
import com.hxb.myandroidapp_1021.core.ui.common.ScanTab
import com.hxb.myandroidapp_1021.core.ui.common.ToolInfoRow
import com.hxb.myandroidapp_1021.core.ui.components.FormFilter
import com.hxb.myandroidapp_1021.core.ui.components.ScanControlButton
import com.hxb.myandroidapp_1021.core.ui.components.ScanControlButtons
import com.hxb.myandroidapp_1021.core.ui.components.ScanTabs
import com.hxb.myandroidapp_1021.core.ui.components.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.ToolsInfoList
import com.hxb.myandroidapp_1021.core.ui.components.ToolsScanList
import com.hxb.myandroidapp_1021.core.ui.components.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.TopInfo
import com.hxb.myandroidapp_1021.core.ui.components.list.ManualPickingList
import com.hxb.myandroidapp_1021.core.ui.components.list.ScanListViewport
import com.hxb.myandroidapp_1021.core.ui.components.rememberScanFeedback
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.picking.presentation.list.PickingListViewModel

@Composable
fun PickingScanScreen(
    viewModel: PickingScanViewModel,
    flowViewModel: PickingListViewModel,
    onBackClick: () -> Unit = {},
    onSubmittedClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onScanConfigClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showManual by rememberSaveable { mutableStateOf(false) }
    // 人工拣选切换时不销毁扫描页的页签、内外两层滚动位置和已测高度
    val scanStateHolder = rememberSaveableStateHolder()
    BackHandler(enabled = showManual) { showManual = false }
    // 恢复时启动提示音队列并预加载；暂停或销毁时停止盘存并释放提示音
    LifecycleResumeEffect(viewModel) {
        viewModel.startScanSound()
        onPauseOrDispose {
            viewModel.stopRfidScan()
            viewModel.stopScanSound()
        }
    }

    // 实体侧边键/扳机只在扫描内容显示且页面 resumed 时监听，进入人工页或打开确认抽屉即注销
    val listenScanKeys = !showManual && !uiState.showConfirmDrawer
    LifecycleResumeEffect(viewModel, listenScanKeys) {
        if (listenScanKeys) viewModel.startScanKeyListener()
        onPauseOrDispose { viewModel.stopScanKeyListener() }
    }

    if (showManual) {
        ManualPickingList(
            readList = uiState.readList,
            unreadList = uiState.unreadList,
            lineNo = { it.lineNo },
            title = { it.description },
            fields = { it.displayFields() },
            onBackClick = { showManual = false },
            onHomeClick = onHomeClick,
            onConfirmToggleRead = viewModel::toggleRead
        )
    } else {
        scanStateHolder.SaveableStateProvider("scan") {
            PickingScanContent(
                uiState = uiState,
                onRfidScanClick = viewModel::toggleRfidScan,
                onManualClick = {
                    viewModel.stopScanKeyListener()
                    viewModel.stopRfidScan()
                    showManual = true
                },
                onNotificationDismiss = viewModel::onNotificationDismiss,
                onBackClick = onBackClick,
                onConfirmClick = viewModel::openConfirmDrawer,
                onHomeClick = onHomeClick,
                onScanConfigClick = onScanConfigClick
            )
        }
    }

    if (uiState.showConfirmDrawer) {
        FormFilter(
            error = uiState.submitError,
            title = "本批次拣选共 ${uiState.readList.size} 件",
            confirmText = if (uiState.isSubmitting) "提交中" else "确认本批次拣选",
            confirmEnabled = !uiState.isSubmitting &&
                    !uiState.submitSucceeded &&
                    uiState.readList.isNotEmpty(),
            onConfirm = viewModel::submitBatch,
            onDismiss = viewModel::dismissConfirmDrawer,
            closeRequest = uiState.submitSucceeded,
            onClosed = {
                uiState.submittedOrder?.let { order ->
                    viewModel.completeSubmit()
                    flowViewModel.confirmPicked(order)
                    onSubmittedClick()
                }
            }
        ) {
            ToolsInfoList(rows = uiState.readList.map { ToolInfoRow(it.rfid, it.description) })
        }
    }
}

@Composable
fun PickingScanContent(
    uiState: MPickingScanUiState,
    onRfidScanClick: () -> Unit,
    onManualClick: () -> Unit,
    onNotificationDismiss: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onConfirmClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onScanConfigClick: () -> Unit = {}
) {
    val bgColor = MaterialTheme.colorScheme.background
    val order = uiState.order
    val infoFields = listOf(
        DisplayField("拣选单号", order?.orderNo.orEmpty()),
        DisplayField("借用单号", order?.borrowOrderNo.orEmpty()),
        DisplayField("单据状态", order?.status?.label.orEmpty()),
        DisplayField("归属车间", order?.workshop.orEmpty()),
        DisplayField("工班", order?.workGroup.orEmpty()),
        DisplayField("借用人", order?.borrower.orEmpty()),
        DisplayField("待拣数量", "${uiState.tools.size}件"),
        DisplayField("计划日期", order?.plannedDate.orEmpty()),
        DisplayField("创建人", order?.createdBy.orEmpty()),
        DisplayField("创建时间", order?.createdAt.orEmpty()),
        DisplayField("最后更新人", order?.updatedBy.orEmpty()),
        DisplayField("最后更新时间", order?.updatedAt.orEmpty())
    )
    var selectedTab by rememberSaveable { mutableStateOf(ScanTab.All) }
    val toolsListState = rememberLazyListState()
    val readList = uiState.readList
    val unreadList = uiState.unreadList
    val isConfirmEnabled = !uiState.isLoading && readList.isNotEmpty() && !uiState.isSubmitting
    val visibleTools = when (selectedTab) {
        ScanTab.All -> uiState.tools
        ScanTab.Read -> readList
        ScanTab.Unread -> unreadList
    }
    val feedback = rememberScanFeedback(uiState.isScanning, readList.map { it.lineNo })
    val tabLabels = listOf(
        "全部 ${uiState.tools.size}",
        "已拣选 ${readList.size}",
        "未拣选 ${unreadList.size}"
    )

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = "扫描拣选",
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
            ScanListViewport(
                header = { TopInfo(fields = infoFields) },
                controls = {
                    ScanControlButtons(
                        isScanning = uiState.isScanning,
                        onScanClick = onRfidScanClick,
                        scanEnabled = !uiState.isLoading,
                        secondButton = ScanControlButton(
                            "人工拣选",
                            onClick = onManualClick,
                            enabled = !uiState.isLoading
                        ),
                        thirdButton = ScanControlButton(
                            "确认",
                            onClick = onConfirmClick,
                            enabled = isConfirmEnabled
                        )
                    )

                    ScanTabs(
                        labels = tabLabels,
                        feedback = feedback,
                        selectedIndex = selectedTab.ordinal,
                        onTabSelected = { selectedTab = ScanTab.entries[it] }
                    )
                }
            ) { listModifier ->
                ToolsScanList(
                    tools = visibleTools,
                    feedback = feedback,
                    key = { it.lineNo },
                    title = { it.description },
                    lineLabel = { "行号 ${it.lineNo.toString().padStart(2, '0')}" },
                    statusText = { it.scanStatusLabel },
                    isRead = { it.isRead },
                    fields = { it.displayFields() },
                    modifier = listModifier,
                    shape = RectangleShape,
                    containerColor = Color.White,
                    listState = toolsListState
                )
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
private fun PickingScanPreview() {
    val tool = MPickingToolScanItem(
        lineNo = 1,
        description = "绝缘手套",
        itemCode = "GJ-001",
        rfid = "RFID-001",
        batchNo = "PC-001",
        warehouse = "电气工具库",
        location = "A1-01",
        unit = "双"
    )
    ToolSystemPdaProjectTheme {
        PickingScanContent(
            uiState = MPickingScanUiState(tools = listOf(tool)),
            onRfidScanClick = {},
            onManualClick = {}
        )
    }
}
