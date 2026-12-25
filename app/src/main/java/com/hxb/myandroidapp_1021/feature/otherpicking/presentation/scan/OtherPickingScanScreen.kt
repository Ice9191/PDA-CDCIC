package com.hxb.myandroidapp_1021.feature.otherpicking.presentation.scan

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.enums.ScanTab
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.model.ScanControlButton
import com.hxb.myandroidapp_1021.core.ui.model.ToolInfoRow
import com.hxb.myandroidapp_1021.core.ui.components.animation.rememberScanFeedback
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.button.ScanControlButtons
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.core.ui.components.info.TopInfo
import com.hxb.myandroidapp_1021.core.ui.components.list.ManualPickingList
import com.hxb.myandroidapp_1021.core.ui.components.list.ToolsInfoList
import com.hxb.myandroidapp_1021.core.ui.components.list.ToolsScanList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.tab.ScanTabs
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feedback.business.otherpicking.OtherPickingScanFeedback

@Composable
fun OtherPickingScanScreen(
    viewModel: OtherPickingScanViewModel,

    onBackClick: () -> Unit = {},
    onSubmittedClick: () -> Unit = {},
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
            viewModel.stopRfidScan()
            viewModel.stopScanSound()
        }
    }

    val listenScanKeys = uiState.order?.closed == false && !showManual && !uiState.showConfirmDrawer
    LifecycleResumeEffect(viewModel, listenScanKeys) {
        if (listenScanKeys) viewModel.startScanKeyListener()
        onPauseOrDispose { viewModel.stopScanKeyListener() }
    }

    if (showManual) {
        ManualPickingList(
            readList = uiState.readList,
            unreadList = uiState.unreadList,
            lineNo = { it.lineNo },
            title = { it.cardTitle },
            fields = { it.displayFields() },
            initialTab = 0,
            emptyReadText = OtherPickingScanFeedback.emptyReadTools(actionLabel = "拣选"),
            emptyUnreadText = OtherPickingScanFeedback.emptyUnreadTools(actionLabel = "拣选"),
            onBackClick = { showManual = false },
            onHomeClick = onHomeClick,
            onConfirmToggleRead = viewModel::toggleRead
        )
    } else {
        scanStateHolder.SaveableStateProvider("scan") {
            OtherPickingScanContent(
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
        FilterDrawer(
            error = uiState.submitError,
            title = OtherPickingScanFeedback.batchSummary(count = uiState.readList.size),
            confirmText = if (uiState.isSubmitting) "提交中" else OtherPickingScanFeedback.CONFIRM_BATCH,
            confirmEnabled = !uiState.isSubmitting &&
                    !uiState.submitSucceeded &&
                    uiState.readList.isNotEmpty(),
            onConfirm = viewModel::submitBatch,
            onDismiss = viewModel::dismissConfirmDrawer,
            closeRequest = uiState.submitSucceeded,
            onClosed = {
                viewModel.finishSubmit()
                onSubmittedClick()
            }
        ) {
            ToolsInfoList(rows = uiState.readList.map { ToolInfoRow(it.rfid, it.description) })
        }
    }
}

@Composable
private fun OtherPickingScanContent(
    uiState: MOtherPickingScanUiState,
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
        DisplayField("拣选单号", order?.pickingOrderNo.orEmpty()),
        DisplayField("上游类型", order?.upstreamType?.label.orEmpty()),
        DisplayField("上游单号", order?.upstreamNo.orEmpty()),
        DisplayField("车间", order?.workshop.orEmpty()),
        DisplayField("工班", order?.workGroup.orEmpty()),
        DisplayField("计划日期", order?.plannedDate.orEmpty()),
        DisplayField("待拣数量", "${uiState.tools.size}件")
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
    val isConfirmEnabled =
        uiState.order?.closed == false && uiState.readList.isNotEmpty() && !uiState.isSubmitting
    val readList = uiState.readList
    val visibleTools = when (selectedTab) {
        ScanTab.All -> uiState.tools
        ScanTab.Read -> readList
        ScanTab.Unread -> uiState.unreadList
    }
    val feedback = rememberScanFeedback(uiState.isScanning, readList.map { it.lineNo })
    val tabLabels = listOf(
        "全部 ${uiState.tools.size}",
        "已拣选 ${readList.size}",
        "未拣选 ${uiState.unreadList.size}"
    )

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = "其他扫描拣选",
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
                                scanEnabled = uiState.order?.closed == false,
                                secondButton = ScanControlButton(
                                    "人工拣选",
                                    onClick = onManualClick,
                                    enabled = uiState.order?.closed == false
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
                    }
                }

                item {
                    ToolsScanList(
                        tools = visibleTools,
                        feedback = feedback,
                        key = { it.lineNo },
                        title = { it.cardTitle },
                        lineLabel = { it.lineLabel },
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

@Preview(showBackground = true)
@Composable
private fun OtherPickingScanContentPreview() {
    ToolSystemPdaProjectTheme {
        OtherPickingScanContent(
            uiState = MOtherPickingScanUiState(),
            onRfidScanClick = {},
            onManualClick = {}
        )
    }
}
