package com.hxb.myandroidapp_1021.feature.putaway.presentation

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.common.InputFocusDismissal
import com.hxb.myandroidapp_1021.core.ui.common.LocalNavigationInputLocked
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayOrder

@Composable
fun PutawayListScreen(
    flowViewModel: PutawayListViewModel,
    onBackClick: () -> Unit = {},
    onStartPutawayClick: () -> Unit = {}
) {
    val uiState by flowViewModel.uiState.collectAsStateWithLifecycle()

    PutawayListContent(
        uiState = uiState,
        onSearchQueryChange = flowViewModel::onSearchQueryChange,
        onClearSearchQuery = flowViewModel::clearSearchQuery,
        onFilterChange = flowViewModel::onFilterChange,
        onRefresh = flowViewModel::refresh,
        onLoadMore = flowViewModel::loadMore,
        onRetryLoadMore = flowViewModel::retryLoadMore,
        onDismissToast = flowViewModel::dismissToast,
        onBackClick = onBackClick,
        onStartPutawayClick = { order ->
            flowViewModel.selectOrder(order)
            onStartPutawayClick()
        }
    )
}

@Composable
fun PutawayListContent(
    uiState: PutawayListUiState,
    onSearchQueryChange: (String) -> Unit,
    onClearSearchQuery: () -> Unit = { onSearchQueryChange("") },
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit = {},
    onRetryLoadMore: () -> Unit = {},
    onDismissToast: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onStartPutawayClick: (PutawayOrder) -> Unit = {},
    onFilterChange: (PutawayFilter) -> Unit = {}
) {
    val pageBg = MaterialTheme.colorScheme.background
    val focusManager = LocalFocusManager.current
    val clearFocus = { focusManager.clearFocus() }
    val pager = uiState.pager

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = pageBg,
        topBar = {
            TopAppBar(
                // 原标题“工器具上架”与《工器具库系统文档v2》“1.3.3 上架单”命名不一致，同步改为“上架单”。
                title = "上架单",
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
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    OutlinedInputField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = "上架单号 / 入库单号",
                        showClearButton = true,
                        onClear = onClearSearchQuery
                    )

                    // 状态筛选与已加载条数行：左侧单据状态下拉筛选，右侧展示已加载条数与总条数。
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusFilterDropdown(
                            selectedFilter = uiState.selectedFilter,
                            onFilterChange = {
                                clearFocus()
                                onFilterChange(it)
                            }
                        )
                        Text(
                            text = "已加载 ${pager.items.size} / ${pager.overallTotal} 条",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }

                    PagedOrderList(
                        state = pager,
                        items = pager.items,
                        key = { it.orderNo },
                        emptyText = "暂无上架单",
                        onRefresh = onRefresh,
                        onLoadMore = onLoadMore,
                        onRetryLoadMore = onRetryLoadMore,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { order ->
                        PutawayOrderCard(
                            order = order,
                            onStartPutawayClick = {
                                clearFocus()
                                onStartPutawayClick(order)
                            }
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

@Composable
private fun StatusFilterDropdown(
    selectedFilter: PutawayFilter,
    onFilterChange: (PutawayFilter) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .clickable { expanded = true }
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedFilter.label,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Show filter",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        if (LocalNavigationInputLocked.current) return@Box
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            PutawayFilter.entries.forEachIndexed { index, option ->
                if (index > 0) {
                    HorizontalDivider()
                }
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            fontSize = 14.sp,
                            color = if (option == selectedFilter) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    },
                    onClick = {
                        expanded = false
                        onFilterChange(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun PutawayOrderCard(
    order: PutawayOrder,
    onStartPutawayClick: () -> Unit
) {
    val themeBlue = MaterialTheme.colorScheme.primary
    val textDark = MaterialTheme.colorScheme.onSurface
    val textGray = MaterialTheme.colorScheme.onSurfaceVariant
    val pageBg = MaterialTheme.colorScheme.background
    val completed = order.displayCompletedCount
    val total = order.displayTotalCount
    val fields = listOf(
        DisplayField("入库单号", order.inboundOrderNo),
        DisplayField("仓库", order.displayWarehouse.ifBlank { "-" }),
        DisplayField("上架人", order.operator.ifBlank { "-" }),
        DisplayField("上架时间", order.putawayTime.ifBlank { "-" })
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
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
                text = order.orderNo,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = textDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = order.status.label,
                    fontSize = 13.sp,
                    color = themeBlue,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Button(
                    onClick = onStartPutawayClick,
                    modifier = Modifier
                        .height(30.dp)
                        .wrapContentWidth(),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = themeBlue)
                ) {
                    Text(
                        text = "开始上架",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 1.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            fields.forEach { field ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = field.label,
                        fontSize = 13.sp,
                        color = textGray,
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline()
                    )
                    Text(
                        text = field.value,
                        fontSize = 13.sp,
                        color = textDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(start = 16.dp)
                            .alignByBaseline()
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "上架进度 $completed/$total",
                    fontSize = 13.sp,
                    color = textGray
                )
                LinearProgressIndicator(
                    progress = {
                        if (total > 0) (completed.toFloat() / total).coerceIn(0f, 1f) else 0f
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp),
                    color = AppColors.Progress,
                    trackColor = AppColors.UnreadBackground,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
            }
        }

        HorizontalDivider(thickness = 8.dp, color = pageBg)
    }
}

@Preview(showBackground = true)
@Composable
private fun PutawayListContentPreview() {
    ToolSystemPdaProjectTheme {
        PutawayListContent(
            uiState = PutawayListUiState(),
            onSearchQueryChange = {},
            onRefresh = {}
        )
    }
}
