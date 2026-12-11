package com.hxb.myandroidapp_1021.feature.picking.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
        PickingManualContent(
            uiState = uiState,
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
                // 抽屉收起后再回写列表并跳转，避免跳转过程中抽屉仍在收起。
                val orderNo = uiState.order?.orderNo.orEmpty()
                val rfids = uiState.readList.map { it.rfid }
                viewModel.completeSubmit()
                flowViewModel.confirmPicked(orderNo, rfids)
                onSubmittedClick()
            }
        ) {
            ToolsInfoList(rows = uiState.readList.map { ToolInfoRow(it.rfid, it.description) })
        }
    }
}

@Composable
fun PickingScanContent(
    uiState: PickingScanUiState,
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
    val listState = rememberLazyListState()
    val toolsListState = rememberLazyListState()
    // 高度随页签保存，重挂载首帧用上次有效高度，避免 0.dp 把已恢复的滚动位置钳回顶部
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
    val isConfirmEnabled =
        !uiState.isLoading && uiState.readList.isNotEmpty() && !uiState.isSubmitting
    val visibleTools = when (selectedTab) {
        ScanTab.All -> uiState.tools
        ScanTab.Read -> uiState.readList
        ScanTab.Unread -> uiState.unreadList
    }
    val tabLabels = listOf(
        "全部 ${uiState.tools.size}",
        "已拣选 ${uiState.readList.size}",
        "未拣选 ${uiState.unreadList.size}"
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
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { viewportHeight = it.height }
            ) {
                item {
                    Column {
                        // === 1. 顶部信息卡片 ===
                        TopInfo(fields = infoFields)
                        HorizontalDivider(thickness = 8.dp, color = bgColor)

                        Column(
                            modifier = Modifier.onSizeChanged { controlsAndTabsHeight = it.height }
                        ) {
                            // === 2. 读取控制区 ===
                            ScanControlButtons(
                                firstButton = ScanControlButton(
                                    text = if (uiState.isScanning) "停止扫描" else "RFID 扫描",
                                    onClick = onRfidScanClick,
                                    enabled = !uiState.isLoading,
                                    containerColor = if (uiState.isScanning) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        null
                                    }
                                ),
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
                            HorizontalDivider(thickness = 8.dp, color = bgColor)

                            // === 3. 三个 Tab ===
                            ScanTabs(
                                labels = tabLabels,
                                selectedIndex = selectedTab.ordinal,
                                onTabSelected = { selectedTab = ScanTab.entries[it] }
                            )
                        }
                    }
                }

                // === 4. Tab 内容 ===
                item {
                    ToolsScanList(
                        tools = visibleTools,
                        key = { it.lineNo },
                        title = { it.description },
                        lineLabel = { "行号 ${it.lineNo.toString().padStart(2, '0')}" },
                        statusText = { it.scanStatusLabel },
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