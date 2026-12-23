package com.hxb.myandroidapp_1021.feature.stockdetail.presentation

import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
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
import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.common.InputFocusDismissal
import com.hxb.myandroidapp_1021.core.ui.common.LocalNavigationInputLocked
import com.hxb.myandroidapp_1021.core.ui.components.button.BottomButton
import com.hxb.myandroidapp_1021.core.ui.components.dialog.ConfirmDialog
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.QualityStatus
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockDetail

@Composable
fun StockDetailListScreen(
    viewModel: StockDetailListViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StockDetailListContent(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onRetryLoadMore = viewModel::retryLoadMore,
        onSelectRecord = viewModel::selectRecord,
        onChangeCondition = viewModel::openConditionChange,
        onShowFilters = viewModel::showFilters,
        onDismissToast = viewModel::dismissToast,
        onBackClick = onBackClick
    )
    uiState.selectedRecord?.let { record ->
        StockDetailBottomDrawer(
            title = record.materialDesc,
            status = record.stockStatus,
            fields = listOf(
                DisplayField("RFID编码", record.rfidCode),
                DisplayField("物资编码", record.materialCode),
                DisplayField("物资描述", record.materialDesc),
                DisplayField("计量单位", record.unit),
                DisplayField("物资分类", record.category ?: "未提供"),
                DisplayField("库存状态", record.stockStatus),
                DisplayField("好坏件状态", record.qualityStatus),
                DisplayField("当前故障描述", record.faultDesc ?: "—"),
                DisplayField("仓库", record.warehouseName),
                DisplayField("货位", record.locator ?: "未提供"),
                DisplayField(
                    "是否送检", when (record.needCheck) {
                        true -> "是"; false -> "否"; null -> "未提供"
                    }
                ),
                DisplayField("送检周期", record.checkCycle ?: "—"),
                DisplayField("下次送检日期", record.nextCheckDate ?: "—"),
                DisplayField("最后盘点时间", record.lastStocktakeTime ?: "—"),
                DisplayField("最后更新时间", record.lastUpdateTime ?: "—")
            ),
            onDismiss = viewModel::dismissDetail
        )
    }
    if (uiState.showFilters) {
        StockDetailFormFilter(
            filter = uiState.draftFilter,
            categoryOptions = uiState.categoryOptions,
            error = uiState.filterError,
            onChange = viewModel::onFilterChange,
            onReset = viewModel::resetFilters,
            onConfirm = viewModel::applyFilters,
            onDismiss = viewModel::dismissFilters
        )
    }
    uiState.conditionRecord?.let { record ->
        ConfirmDialog(
            title = "变更好坏件",
            onConfirm = viewModel::confirmConditionChange,
            onDismiss = viewModel::dismissConditionChange
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(record.materialDesc)
                Text(
                    record.rfidCode,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf(QualityStatus.GOOD.label, QualityStatus.BAD.label).forEach { condition ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.onConditionChange(condition) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            modifier = Modifier
                                .size(18.dp)
                                .scale(0.8f),
                            checked = uiState.pendingCondition == condition,
                            onCheckedChange = null
                        )
                        Text(condition)
                    }
                }
            }
        }
    }
}

@Composable
fun StockDetailListContent(
    uiState: StockDetailListUiState,
    onSearchQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onSelectRecord: (String) -> Unit,
    onChangeCondition: (String) -> Unit,
    onShowFilters: () -> Unit,
    onDismissToast: () -> Unit,
    onBackClick: () -> Unit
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
                title = "库存明细",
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
                        placeholder = "物资编码 / 名称 / RFID",
                        showClearButton = true
                    )

                    // 筛选与已加载条数行：左侧筛选入口，右侧展示已加载条数与总条数。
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
                        key = { it.rfidCode },
                        emptyText = "暂无库存明细",
                        onRefresh = onRefresh,
                        onLoadMore = onLoadMore,
                        onRetryLoadMore = onRetryLoadMore,
                        autoLoadMore = uiState.searchQuery.isBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { record ->
                        val onCardClick = remember(record.rfidCode, onSelectRecord, focusManager) {
                            { focusManager.clearFocus(); onSelectRecord(record.rfidCode) }
                        }
                        val onCardConditionClick =
                            remember(record.rfidCode, onChangeCondition, focusManager) {
                                { focusManager.clearFocus(); onChangeCondition(record.rfidCode) }
                            }
                        StockDetailCard(
                            record = record,
                            onClick = onCardClick,
                            onChangeCondition = onCardConditionClick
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
 * 点击整条记录查看详情，按钮单独消费点击事件，只打开好坏件变更弹窗。
 */
@Composable
private fun StockDetailCard(
    record: StockDetail,
    onClick: () -> Unit,
    onChangeCondition: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 1.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                record.materialDesc,
                Modifier.weight(1f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    record.stockStatus,
                    Modifier.padding(end = 8.dp),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(
                    onClick = onChangeCondition,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .height(30.dp)
                        .wrapContentWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("变更好坏件", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(
            Modifier.padding(horizontal = 16.dp, vertical = 1.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            StockFieldRow("RFID编码", record.rfidCode)
            StockFieldRow("物资编码", record.materialCode)
            StockFieldRow("计量单位", record.unit)
            StockFieldRow("仓库", record.warehouseName)
            StockFieldRow("货位", record.locator ?: "未提供")
            StockFieldRow(
                label = "好坏件状态",
                value = record.qualityStatus,
                valueColor = conditionValueColor(record.qualityStatus)
            )
        }
        HorizontalDivider(thickness = 8.dp, color = MaterialTheme.colorScheme.background)
    }
}

@Composable
private fun StockFieldRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            label,
            Modifier.alignByBaseline(),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            Modifier
                .weight(1f)
                .alignByBaseline(),
            fontSize = 13.sp,
            textAlign = TextAlign.End,
            color = valueColor
        )
    }
}

/**
 * 好坏件状态文字颜色：好件为蓝色、坏件为红色，其余状态沿用默认文字色。
 */
@Composable
private fun conditionValueColor(condition: String): Color = when (condition) {
    QualityStatus.GOOD.label -> MaterialTheme.colorScheme.primary
    QualityStatus.BAD.label -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurface
}

/**
 * 单件库存详情抽屉，只展示页面传入的数据；遮罩、返回键及关闭按钮上报同一关闭事件。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StockDetailBottomDrawer(
    title: String,
    status: String,
    fields: List<DisplayField>,
    onDismiss: () -> Unit
) {
    if (LocalNavigationInputLocked.current) return

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        dragHandle = null
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "库存详情",
                    Modifier.weight(1f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, shape = RoundedCornerShape(4.dp)) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close inventory details",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    Modifier
                        .padding(vertical = 12.dp)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(4.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(title, Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(status, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                }
                fields.forEach { field ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            field.label,
                            Modifier
                                .weight(0.36f)
                                .alignByBaseline(),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            field.value,
                            Modifier
                                .weight(0.64f)
                                .alignByBaseline(),
                            fontSize = 13.sp,
                            textAlign = TextAlign.End,
                            color = if (field.label == "好坏件状态") {
                                conditionValueColor(field.value)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
            BottomButton(text = "关闭", onClick = onDismiss)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StockDetailListContentPreview() {
    ToolSystemPdaProjectTheme {
        StockDetailListContent(
            uiState = StockDetailListUiState(),
            onSearchQueryChange = {},
            onRefresh = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onSelectRecord = {},
            onChangeCondition = {},
            onShowFilters = {},
            onDismissToast = {},
            onBackClick = {}
        )
    }
}
