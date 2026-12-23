package com.hxb.myandroidapp_1021.feature.otherputaway.presentation

import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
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
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.components.dialog.ConfirmDialog
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.common.model.ScanControlButton
import com.hxb.myandroidapp_1021.core.ui.components.button.ScanControlButtons
import com.hxb.myandroidapp_1021.core.ui.components.tab.ScanTabs
import com.hxb.myandroidapp_1021.core.ui.common.rememberScanFeedback
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.list.ToolsScanList
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.info.TopInfo
import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.common.enums.ScanTab

/**
 * 其他上架扫描页；人工读取、单条上架抽屉与批量上架弹窗都在本页完成，确认成功后留在本页继续上架。
 */
@Composable
fun OtherPutawayScanScreen(
    viewModel: OtherPutawayScanViewModel,
    listViewModel: OtherPutawayListViewModel,
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onScanConfigClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showManual by rememberSaveable { mutableStateOf(false) }
    // 人工读取切换时不销毁扫描页的页签、内外两层滚动位置和已测高度
    val scanStateHolder = rememberSaveableStateHolder()
    BackHandler(enabled = showManual) { showManual = false }
    // 恢复时启动提示音队列并预加载；暂停或销毁时停止扫描并释放提示音
    LifecycleResumeEffect(viewModel) {
        viewModel.startScanSound()
        onPauseOrDispose {
            viewModel.stopScan()
            viewModel.stopScanSound()
        }
    }

    // 实体侧边键/扳机只在扫描内容显示且页面 resumed 时监听，进入人工页即注销
    val listenScanKeys = !showManual
    LifecycleResumeEffect(viewModel, listenScanKeys) {
        if (listenScanKeys) viewModel.startScanKeyListener()
        onPauseOrDispose { viewModel.stopScanKeyListener() }
    }

    if (showManual) {
        OtherPutawayManualContent(
            uiState = uiState,
            onBackClick = { showManual = false },
            onHomeClick = onHomeClick,
            onConfirmToggleRead = viewModel::toggleRead
        )
    } else {
        scanStateHolder.SaveableStateProvider("scan") {
            OtherPutawayScanContent(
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
            title = "上架确认",
            resetText = "取消",
            onReset = viewModel::dismissConfirmDrawer,
            confirmText = if (uiState.isSubmitting) "提交中" else "确认上架",
            confirmEnabled = !uiState.isSubmitting &&
                    selectedTool.isRead &&
                    uiState.draftLocation.isNotBlank(),
            onConfirm = { viewModel.confirmPutaway(listViewModel::updateOrder) },
            onDismiss = viewModel::dismissConfirmDrawer
        ) {
            PutawayDrawerFieldRow("物资编码", selectedTool.itemCode)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "物资描述",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = selectedTool.description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            PutawayDrawerFieldRow("RFID编码", selectedTool.rfid)
            Text(
                text = "实际货位",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // 实际货位不预填系统推荐值，必须扫描或输入后确认。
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

    // 批量上架弹窗：扫描或输入目标货位后，将已读取列表的待上架工器具统一上架
    if (uiState.showBatchPutawayDialog) {
        ConfirmDialog(
            title = "批量上架",
            confirmText = if (uiState.isSubmitting) "提交中" else "确认上架",
            confirmEnabled = !uiState.isSubmitting &&
                    uiState.readList.isNotEmpty() &&
                    uiState.draftLocation.isNotBlank(),
            dismissEnabled = !uiState.isSubmitting,
            onConfirm = { viewModel.confirmBatchPutaway(listViewModel::updateOrder) },
            onDismiss = viewModel::dismissBatchPutawayDialog
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "将已读取的 ${uiState.readList.size} 件工器具上架至以下货位",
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

/**
 * 扫描内容：顶部单据信息、读取控制区与已读取/未读取分页，下方固定高度展示明细。
 */
@Composable
fun OtherPutawayScanContent(
    uiState: OtherPutawayScanUiState,
    onRfidScanClick: () -> Unit,
    onManualClick: () -> Unit,
    onBatchPutawayClick: () -> Unit,
    onToolClick: (Int) -> Unit,
    onNotificationDismiss: () -> Unit,
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onScanConfigClick: () -> Unit = {}
) {
    val bgColor = MaterialTheme.colorScheme.background
    val order = uiState.order
    val infoFields = listOf(
        DisplayField("上架单号", order?.putawayOrderNo.orEmpty()),
        DisplayField("上游类型", order?.upstreamType?.label.orEmpty()),
        DisplayField("上游单号", order?.upstreamNo.orEmpty()),
        DisplayField("创建时间", order?.createdAt.orEmpty()),
        DisplayField("工具数量", "${uiState.tools.size}件")
    )
    var selectedTab by rememberSaveable { mutableStateOf(ScanTab.All) }
    val listState = rememberLazyListState()
    val toolsListState = rememberLazyListState()
    // 高度随页签保存，重挂载首帧用上次有效高度，避免 0.dp 把已恢复的滚动位置钳回顶部
    var viewportHeight by rememberSaveable { mutableIntStateOf(0) }
    var controlsAndTabsHeight by rememberSaveable { mutableIntStateOf(0) }
    val density = LocalDensity.current

    // 明细列表放在外层 LazyColumn 的单个 item 内，需要由它自己消费滚动，避免与外层争抢。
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
                title = "其他扫描上架",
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
                                            uiState.readList.isNotEmpty()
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
                        title = { it.cardTitle },
                        lineLabel = { it.lineLabel },
                        statusText = { it.statusLabel },
                        isRead = { it.isRead },
                        fields = { it.displayFields() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(with(density) {
                                (viewportHeight - controlsAndTabsHeight).coerceAtLeast(0).toDp()
                            })
                            .nestedScroll(listScrollConnection),
                        shape = RectangleShape,
                        containerColor = Color.White,
                        selectedTool = uiState.selectedTool,
                        onItemClick = { onToolClick(it.lineNo) },
                        listState = toolsListState
                    )
                }
            }

            // 顶部提示条：上架成功后显示结果。
            ToastNotification(
                message = uiState.notificationMessage,
                notificationId = uiState.notificationId,
                onDismiss = onNotificationDismiss,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

/**
 * 上架抽屉内的只读字段行：标签在左、值在右。
 */
@Composable
private fun PutawayDrawerFieldRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherPutawayScanContentPreview() {
    ToolSystemPdaProjectTheme {
        OtherPutawayScanContent(
            uiState = OtherPutawayScanUiState(),
            onRfidScanClick = {},
            onManualClick = {},
            onBatchPutawayClick = {},
            onToolClick = {},
            onNotificationDismiss = {}
        )
    }
}
