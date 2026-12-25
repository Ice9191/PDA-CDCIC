package com.hxb.myandroidapp_1021.feature.overduealert.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.components.bar.FilterCountBar
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.card.OverdueAlertCard
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.core.ui.components.input.CalendarSelection
import com.hxb.myandroidapp_1021.core.ui.components.input.DropdownSelection
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.list.PagedOrderList
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feature.overduealert.domain.enums.EOverdueAlertHandleStatus
import com.hxb.myandroidapp_1021.feedback.business.overduealert.OverdueAlertListFeedback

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
        val filter = uiState.draftFilter
        FilterDrawer(
            error = uiState.filterError,
            onReset = viewModel::resetFilters,
            onConfirm = viewModel::applyFilters,
            onDismiss = viewModel::dismissFilters
        ) {
            Text("处理状态", fontSize = 13.sp)
            DropdownSelection(
                options = EOverdueAlertHandleStatus.entries,
                selected = filter.handleStatus,
                onSelect = { viewModel.onFilterChange(filter.copy(handleStatus = it)) },
                label = { it.label },
                contentDescription = "Show handle statuses"
            )
            Text("发生时间", fontSize = 13.sp)
            CalendarSelection(
                startDate = filter.startDate,
                endDate = filter.endDate,
                onStartDateSelect = { viewModel.onFilterChange(filter.copy(startDate = it)) },
                onEndDateSelect = { viewModel.onFilterChange(filter.copy(endDate = it)) }
            )
        }
    }
}

@Composable
private fun OverdueAlertListContent(
    uiState: MOverdueAlertListUiState,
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(Modifier.fillMaxSize()) {
                OutlinedInputField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = "借用人 / 单号 / RFID",
                    showClearButton = true
                )

                FilterCountBar(
                    count = displayItems.size,
                    total = pager.overallTotal,
                    onFilterClick = { clearFocus(); onShowFilters() }
                )

                PagedOrderList(
                    state = pager,
                    items = displayItems,
                    key = { it.alarmId },
                    emptyText = OverdueAlertListFeedback.EMPTY_OVERDUE_ALERT,
                    loadMoreFailedText = OverdueAlertListFeedback.LOAD_MORE_FAILED,
                    noMoreDataText = OverdueAlertListFeedback.NO_MORE_DATA,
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
                        alarmId = alert.alarmId,
                        handleStatus = alert.handleStatus,
                        materialDesc = alert.materialDesc,
                        borrower = alert.borrower,
                        rfidCode = alert.rfidCode,
                        shouldReturnTime = alert.shouldReturnTime,
                        overdueDays = alert.overdueDays,
                        alarmType = alert.alarmType,
                        workOrderNo = alert.workOrderNo,
                        borrowNo = alert.borrowNo,
                        materialCode = alert.materialCode,
                        borrowTime = alert.borrowTime,
                        happenTime = alert.happenTime,
                        alarmContent = alert.alarmContent,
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

@Preview(showBackground = true)
@Composable
private fun OverdueAlertListContentPreview() {
    ToolSystemPdaProjectTheme {
        OverdueAlertListContent(
            uiState = MOverdueAlertListUiState(),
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
