package com.hxb.myandroidapp_1021.feature.returns.presentation.scan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.enums.ScanTab
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.model.ScanControlButton
import com.hxb.myandroidapp_1021.core.ui.components.animation.rememberScanFeedback
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.button.ScanControlButtons
import com.hxb.myandroidapp_1021.core.ui.components.dialog.ConfirmDialog
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.core.ui.components.info.TopInfo
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.ManualPickingList
import com.hxb.myandroidapp_1021.core.ui.components.list.ToolsScanList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.row.DrawerFieldRow
import com.hxb.myandroidapp_1021.core.ui.components.tab.ScanTabs
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.returns.domain.enums.EReturnDetailStatus
import com.hxb.myandroidapp_1021.feedback.business.returns.ReturnScanFeedback

@Composable
fun ReturnScanScreen(
    viewModel: ReturnScanViewModel,
    onSubmitted: () -> Unit,
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onScanConfigClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showManual by rememberSaveable { mutableStateOf(false) }
    val scanStateHolder = rememberSaveableStateHolder()
    BackHandler(enabled = showManual) { showManual = false }
    LifecycleResumeEffect(viewModel) {
        viewModel.startScanSound()
        onPauseOrDispose {
            viewModel.stopScan()
            viewModel.stopScanSound()
        }
    }

    val listenScanKeys = uiState.order != null && !showManual
    LifecycleResumeEffect(viewModel, listenScanKeys) {
        if (listenScanKeys) viewModel.startScanKeyListener()
        onPauseOrDispose { viewModel.stopScanKeyListener() }
    }

    if (showManual) {
        ManualPickingList(
            readList = uiState.readList.filter { it.canPutaway },
            unreadList = uiState.unreadList.filter { it.canPutaway },
            lineNo = { it.lineNo },
            title = { it.description },
            fields = { it.displayFields() },
            initialTab = 0,
            actionLabel = "读取",
            emptyReadText = ReturnScanFeedback.emptyReadTools(actionLabel = "读取"),
            emptyUnreadText = ReturnScanFeedback.emptyUnreadTools(actionLabel = "读取"),
            onBackClick = { showManual = false },
            onHomeClick = onHomeClick,
            onConfirmToggleRead = viewModel::toggleRead
        )
    } else {
        scanStateHolder.SaveableStateProvider("scan") {
            ReturnScanContent(
                uiState = uiState,
                onRfidScanClick = viewModel::toggleRfidScan,
                onManualClick = {
                    viewModel.stopScanKeyListener()
                    viewModel.stopScan()
                    showManual = true
                },
                onBatchPutawayClick = viewModel::openBatchPutawayDialog,
                onToolClick = viewModel::selectTool,
                onNotificationDismiss = viewModel::onNotificationDismiss,
                onBackClick = onBackClick,
                onHomeClick = onHomeClick,
                onScanConfigClick = onScanConfigClick
            )
        }
    }

    val selectedTool = uiState.selectedTool
    if (uiState.showConfirmDrawer && selectedTool != null) {
        FilterDrawer(
            error = uiState.submitError,
            title = ReturnScanFeedback.CONFIRM_PUTAWAY,
            resetText = "取消",
            onReset = viewModel::dismissConfirmDrawer,
            confirmText = if (uiState.isSubmitting) "提交中" else "确认上架",
            confirmEnabled = !uiState.isSubmitting && selectedTool.canPutaway &&
                    selectedTool.isRead && uiState.draftLocation.isNotBlank(),
            onConfirm = { viewModel.confirmPutaway(onSubmitted) },
            onDismiss = viewModel::dismissConfirmDrawer
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DrawerFieldRow("物资编码", selectedTool.itemCode)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "物资描述",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        selectedTool.description,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                DrawerFieldRow("RFID编码", selectedTool.rfid)
                Text(
                    "实际货位",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedInputField(
                    value = uiState.draftLocation,
                    onValueChange = viewModel::onDraftLocationChange,
                    placeholder = "请扫描货位码",
                    scanningPlaceholder = if (uiState.isLocationScanning) "正在扫描货位码..." else null,
                    showSearchIcon = false,
                    horizontalPadding = 0.dp
                )
            }
        }
    }
    if (uiState.showBatchPutawayDialog) {
        ConfirmDialog(
            title = "批量上架",
            confirmText = if (uiState.isSubmitting) "提交中" else "确认上架",
            confirmEnabled = !uiState.isSubmitting &&
                    uiState.readPutawayTools.isNotEmpty() &&
                    uiState.draftLocation.isNotBlank(),
            dismissEnabled = !uiState.isSubmitting,
            onConfirm = { viewModel.confirmBatchPutaway(onSubmitted) },
            onDismiss = viewModel::dismissBatchPutawayDialog
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = ReturnScanFeedback.batchPutawayConfirm(count = uiState.readPutawayTools.size),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "实际货位",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedInputField(
                    value = uiState.draftLocation,
                    onValueChange = viewModel::onDraftLocationChange,
                    placeholder = "请扫描货位码",
                    scanningPlaceholder = if (uiState.isLocationScanning) "正在扫描货位码..." else null,
                    showSearchIcon = false,
                    horizontalPadding = 0.dp
                )
                uiState.submitError?.let { error ->
                    Text(
                        text = error,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun ReturnScanContent(
    uiState: MReturnScanUiState,
    onRfidScanClick: () -> Unit,
    onManualClick: () -> Unit,
    onBatchPutawayClick: () -> Unit,
    onToolClick: (Int) -> Unit,
    onNotificationDismiss: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onScanConfigClick: () -> Unit = {}
) {
    val bgColor = MaterialTheme.colorScheme.background
    val order = uiState.order
    val infoFields = listOf(
        DisplayField("上架单号", order?.orderNo.orEmpty()),
        DisplayField("归还单号", order?.returnOrderNo.orEmpty()),
        DisplayField("工单号", order?.workOrderNo.orEmpty()),
        DisplayField("单据状态", order?.status?.label.orEmpty()),
        DisplayField("上架人", order?.putawayBy.orEmpty().ifBlank { "-" }),
        DisplayField("上架时间", order?.putawayAt.orEmpty().ifBlank { "-" }),
        DisplayField("货位", order?.location.orEmpty().ifBlank { "-" }),
        DisplayField("工具数量", "${uiState.tools.size}件"),
        DisplayField("创建人", order?.createdBy.orEmpty()),
        DisplayField("创建时间", order?.createdAt.orEmpty()),
        DisplayField("最后更新人", order?.updatedBy.orEmpty()),
        DisplayField("最后更新时间", order?.updatedAt.orEmpty())
    )
    var selectedTab by rememberSaveable { mutableStateOf(ScanTab.All) }
    val listState = rememberLazyListState()
    val toolsListState = rememberLazyListState()
    var viewportHeight by rememberSaveable { mutableIntStateOf(0) }
    var controlsAndTabsHeight by rememberSaveable { mutableIntStateOf(0) }
    val density = LocalDensity.current

    val listScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset = available

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity =
                available
        }
    }
    val readList = uiState.readList
    val visibleTools = when (selectedTab) {
        ScanTab.All -> uiState.tools
        ScanTab.Read -> readList
        ScanTab.Unread -> uiState.unreadList
    }
    val feedback = rememberScanFeedback(uiState.isScanning, readList.map { it.lineNo })
    val tabLabels = listOf(
        "全部 ${uiState.tools.size}",
        "已读取 ${readList.size}",
        "未读取 ${uiState.unreadList.size}"
    )

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = "扫描归还上架",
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
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { viewportHeight = it.height }
            ) {
                item {
                    Column {
                        TopInfo(fields = infoFields)
                        HorizontalDivider(thickness = 8.dp, color = bgColor)

                        Column(
                            modifier = Modifier.onSizeChanged { controlsAndTabsHeight = it.height }
                        ) {
                            ScanControlButtons(
                                isScanning = uiState.isScanning,
                                onScanClick = onRfidScanClick,
                                scanEnabled = uiState.order != null,
                                secondButton = ScanControlButton(
                                    "人工读取",
                                    onClick = onManualClick,
                                    enabled = uiState.order != null
                                ),
                                thirdButton = ScanControlButton(
                                    text = "批量上架",
                                    onClick = onBatchPutawayClick,
                                    enabled = uiState.order != null &&
                                            !uiState.isSubmitting &&
                                            uiState.readPutawayTools.isNotEmpty()
                                )
                            )

                            ScanTabs(
                                labels = tabLabels,
                                feedback = feedback,
                                selectedIndex = selectedTab.ordinal,
                                onTabSelected = { selectedTab = ScanTab.entries[it] }
                            )
                        }
                    }
                }

                item {
                    ToolsScanList(
                        tools = visibleTools,
                        feedback = feedback,
                        key = { it.lineNo },
                        title = { it.description },
                        lineLabel = { "行号 ${it.lineNo.toString().padStart(2, '0')}" },
                        statusText = { it.status.label },
                        isRead = { it.isRead },
                        fields = { tool -> tool.displayFields() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(with(density) {
                                (viewportHeight - controlsAndTabsHeight).coerceAtLeast(0).toDp()
                            })
                            .nestedScroll(listScrollConnection),
                        shape = RectangleShape,
                        containerColor = Color.White,
                        selectedTool = uiState.selectedTool,
                        onItemClick = { tool -> onToolClick(tool.lineNo) },
                        statusContentColor = { tool ->
                            when (tool.status) {
                                EReturnDetailStatus.DAMAGED -> AppColors.DamagedText
                                EReturnDetailStatus.PENDING_INSPECTION -> AppColors.InspectionText
                                else -> null
                            }
                        },
                        statusContainerColor = { tool ->
                            when (tool.status) {
                                EReturnDetailStatus.DAMAGED -> AppColors.DamagedBackground
                                EReturnDetailStatus.PENDING_INSPECTION -> AppColors.InspectionBackground
                                else -> null
                            }
                        },
                        listState = toolsListState
                    )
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
private fun ReturnScanContentPreview() {
    ToolSystemPdaProjectTheme {
        ReturnScanContent(
            uiState = MReturnScanUiState(),
            onRfidScanClick = {},
            onManualClick = {},
            onBatchPutawayClick = {},
            onToolClick = {}
        )
    }
}
