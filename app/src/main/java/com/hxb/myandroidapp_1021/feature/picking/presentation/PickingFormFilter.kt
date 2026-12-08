package com.hxb.myandroidapp_1021.feature.picking.presentation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.CalendarSelection
import com.hxb.myandroidapp_1021.core.ui.components.DropdownSelection
import com.hxb.myandroidapp_1021.core.ui.components.FormFilter
import com.hxb.myandroidapp_1021.core.ui.components.InputFieldOne
import com.hxb.myandroidapp_1021.feature.picking.domain.model.PickingStatus

/**
 * 工单拣选筛选面板内容：单据状态、工班和计划日期；骨架与按钮由 FormFilter 提供。
 * 单据状态用下拉框选择；工班只读，点击由调用页面打开查询弹窗（候选较多，需要按关键字筛选）。
 * 计划日期用日历组件选择，只选一侧时按单边条件筛选，两侧都选时包含起止两天。
 */
@Composable
fun PickingFormFilter(
    filter: PickingListFilter,
    error: String?,
    onChange: (PickingListFilter) -> Unit,
    onWorkGroupClick: () -> Unit,
    onReset: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    FormFilter(
        error = error,
        onReset = onReset,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    ) {
        Text("单据状态", fontSize = 13.sp)
        DropdownSelection(
            options = PickingStatus.entries,
            selected = filter.status,
            onSelect = { onChange(filter.copy(status = it)) },
            label = { it.label },
            contentDescription = "Show picking statuses"
        )
        Text("工班", fontSize = 13.sp)
        InputFieldOne(
            value = filter.workGroup.orEmpty(),
            onValueChange = {},
            placeholder = "请选择工班",
            modifier = Modifier.fillMaxWidth(),
            showSearchIcon = false,
            horizontalPadding = 0.dp,
            onClick = onWorkGroupClick
        )
        Text("计划日期", fontSize = 13.sp)
        CalendarSelection(
            startDate = filter.startDate,
            endDate = filter.endDate,
            onStartDateSelect = { onChange(filter.copy(startDate = it)) },
            onEndDateSelect = { onChange(filter.copy(endDate = it)) }
        )
    }
}
