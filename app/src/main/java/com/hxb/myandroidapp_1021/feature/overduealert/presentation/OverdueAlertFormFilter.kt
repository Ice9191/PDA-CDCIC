package com.hxb.myandroidapp_1021.feature.overduealert.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.input.CalendarSelection
import com.hxb.myandroidapp_1021.core.ui.components.input.DropdownSelection
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.AlarmHandleStatus
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.OverdueAlertFilterState

/**
 * 超期告警筛选面板内容：处理状态和发生时间；骨架与按钮由 FilterDrawer 提供。
 */
@Composable
fun OverdueAlertFormFilter(
    filter: OverdueAlertFilterState,
    error: String?,
    onChange: (OverdueAlertFilterState) -> Unit,
    onReset: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    FilterDrawer(
        error = error,
        onReset = onReset,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    ) {
        Text("处理状态", fontSize = 13.sp)
        DropdownSelection(
            options = AlarmHandleStatus.entries,
            selected = filter.handleStatus,
            onSelect = { onChange(filter.copy(handleStatus = it)) },
            label = { it.label },
            contentDescription = "Show handle statuses"
        )
        Text("发生时间", fontSize = 13.sp)
        CalendarSelection(
            startDate = filter.startDate,
            endDate = filter.endDate,
            onStartDateSelect = { onChange(filter.copy(startDate = it)) },
            onEndDateSelect = { onChange(filter.copy(endDate = it)) }
        )
    }
}
