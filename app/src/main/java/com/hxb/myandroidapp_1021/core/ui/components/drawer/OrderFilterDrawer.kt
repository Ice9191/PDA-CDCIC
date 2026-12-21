package com.hxb.myandroidapp_1021.core.ui.components.drawer

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.CalendarSelection
import com.hxb.myandroidapp_1021.core.ui.components.DropdownSelection
import com.hxb.myandroidapp_1021.core.ui.components.FormFilter
import com.hxb.myandroidapp_1021.core.ui.components.InputFieldOne
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 按状态、工班和计划日期筛选单据。
 */
@Composable
fun <T> OrderFilterDrawer(
    statuses: List<T>,
    status: T?,
    statusLabel: (T) -> String,
    workGroup: String?,
    startDate: String,
    endDate: String,
    error: String?,
    onStatusChange: (T?) -> Unit,
    onStartDateChange: (String) -> Unit,
    onEndDateChange: (String) -> Unit,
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
            options = statuses,
            selected = status,
            onSelect = onStatusChange,
            label = statusLabel,
            contentDescription = "Show picking statuses"
        )
        Text("工班", fontSize = 13.sp)
        InputFieldOne(
            value = workGroup.orEmpty(),
            onValueChange = {},
            placeholder = "请选择工班",
            modifier = Modifier.fillMaxWidth(),
            showSearchIcon = false,
            horizontalPadding = 0.dp,
            onClick = onWorkGroupClick
        )
        Text("计划日期", fontSize = 13.sp)
        CalendarSelection(
            startDate = startDate,
            endDate = endDate,
            onStartDateSelect = onStartDateChange,
            onEndDateSelect = onEndDateChange
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OrderFilterDrawerPreview() {
    ToolSystemPdaProjectTheme {
        OrderFilterDrawer(
            statuses = listOf("未拣选", "部分拣选", "已拣选", "已关闭"),
            status = "未拣选",
            statusLabel = { it },
            workGroup = "一班",
            startDate = "2026-12-01",
            endDate = "2026-12-21",
            error = null,
            onStatusChange = {},
            onStartDateChange = {},
            onEndDateChange = {},
            onWorkGroupClick = {},
            onReset = {},
            onConfirm = {},
            onDismiss = {}
        )
    }
}
