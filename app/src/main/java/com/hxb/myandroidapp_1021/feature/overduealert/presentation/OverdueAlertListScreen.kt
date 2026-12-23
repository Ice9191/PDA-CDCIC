package com.hxb.myandroidapp_1021.feature.overduealert.presentation

import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.common.InputFocusDismissal
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.OverdueAlert

@Composable
fun OverdueAlertListScreen(
    viewModel: OverdueAlertListViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OverdueAlertListContent(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onRetryLoadMore = viewModel::retryLoadMore,
        onToggleExpanded = viewModel::toggleExpanded,
        onShowFilters = viewModel::showFilters,
        onDismissToast = viewModel::dismissToast,
        onBackClick = onBackClick
    )
    if (uiState.showFilters) {
        OverdueAlertFormFilter(
            filter = uiState.draftFilter,
            error = uiState.filterError,
            onChange = viewModel::onFilterChange,
            onReset = viewModel::resetFilters,
            onConfirm = viewModel::applyFilters,
            onDismiss = viewModel::dismissFilters
        )
    }
}

@Composable
fun OverdueAlertListContent(
    uiState: OverdueAlertListUiState,
    onSearchQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onToggleExpanded: (String) -> Unit,
    onShowFilters: () -> Unit,
    onDismissToast: () -> Unit,
    onBackClick: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val clearFocus = { focusManager.clearFocus() }
    val pager = uiState.pager
    val displayItems = remember(pager.items, uiState.searchQuery) { uiState.filteredItems() }

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = "超期告警",
                modifier = Modifier.pointerInput(Unit) { detectTapGestures(onTap = { clearFocus() }) },
                onBackClick = { clearFocus(); onBackClick() }
            )
        }
    ) { paddingValues ->
        InputFocusDismissal(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Box(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize()) {
                    OutlinedInputField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = "借用人 / 单号 / RFID",
                        showClearButton = true
                    )

                    // 筛选与已加载条数行：与库存明细页保持完全一致的布局与高度。
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { clearFocus(); onShowFilters() },
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) { Text("筛选", fontSize = 13.sp) }

                        Text(
                            text = "已加载 ${displayItems.size} / ${pager.overallTotal} 条",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }

                    PagedOrderList(
                        state = pager,
                        items = displayItems,
                        key = { it.alarmId },
                        emptyText = "暂无超期告警",
                        onRefresh = onRefresh,
                        onLoadMore = onLoadMore,
                        onRetryLoadMore = onRetryLoadMore,
                        autoLoadMore = uiState.searchQuery.isBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { alert ->
                        val onCardToggle = remember(alert.alarmId, onToggleExpanded, focusManager) {
                            { focusManager.clearFocus(); onToggleExpanded(alert.alarmId) }
                        }
                        OverdueAlertCard(
                            alert = alert,
                            expanded = alert.alarmId in uiState.expandedAlertIds,
                            onToggleExpanded = onCardToggle
                        )
                    }
                }

                ToastNotification(
                    message = pager.toastMessage,
                    notificationId = pager.toastId,
                    onDismiss = onDismissToast,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}

/**
 * 单条告警卡片：摘要字段常显，详情字段与告警内容框随展开显示；条目高度由文本长度决定。
 */
@Composable
private fun OverdueAlertCard(alert: OverdueAlert, expanded: Boolean, onToggleExpanded: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                alert.alarmId.ifBlank { "未提供" },
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    alert.handleStatus?.takeIf { it.isNotBlank() } ?: "未提供",
                    modifier = Modifier
                        .widthIn(max = 96.dp)
                        .padding(end = 8.dp),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(
                    onClick = onToggleExpanded,
                    modifier = Modifier
                        .height(30.dp)
                        .wrapContentWidth(),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        if (expanded) "收起" else "展开",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 1.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            OverdueAlertField("器具名称", alert.materialDesc)
            OverdueAlertField("借用人", alert.borrower)
            OverdueAlertField("RFID 编码", alert.rfidCode)
            OverdueAlertField("应还时间", alert.shouldReturnTime)
            OverdueAlertField(
                "超期天数",
                alert.overdueDays?.let { "$it 天" },
                color = MaterialTheme.colorScheme.error
            )
        }
        if (expanded) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 1.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                OverdueAlertField("告警类型", alert.alarmType)
                OverdueAlertField("工单号", alert.workOrderNo)
                OverdueAlertField("借用单号", alert.borrowNo)
                OverdueAlertField("物资编码", alert.materialCode)
                OverdueAlertField("借出时间", alert.borrowTime)
                OverdueAlertField("发生时间", alert.happenTime)
                OverdueAlertField("处理状态", alert.handleStatus)
                AlarmContentRow("告警内容", alert.alarmContent)
            }
        }
    }
}

/**
 * 按可用宽度分配标签和值的空间，长文本自动换行，不按模拟数据限制行数或条目高度。
 */
@Composable
private fun OverdueAlertField(
    label: String,
    value: String?,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            label,
            modifier = Modifier.alignByBaseline(),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value?.takeIf { it.isNotBlank() } ?: "未提供",
            modifier = Modifier
                .weight(1f)
                .alignByBaseline(),
            fontSize = 13.sp,
            textAlign = TextAlign.End,
            color = color
        )
    }
}

/**
 * 告警内容只读展示行：右侧边框铺满剩余宽度，与左侧标签留出间距，高度随内容行数自动增减。
 */
@Composable
private fun AlarmContentRow(label: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 32.dp)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            val displayText = value?.takeIf { it.isNotBlank() }
            Text(
                text = displayText ?: "未提供",
                fontSize = 13.sp,
                color = if (displayText != null) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OverdueAlertListContentPreview() {
    ToolSystemPdaProjectTheme {
        OverdueAlertListContent(
            uiState = OverdueAlertListUiState(),
            onSearchQueryChange = {},
            onRefresh = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onToggleExpanded = {},
            onShowFilters = {},
            onDismissToast = {}
        )
    }
}
