package com.hxb.myandroidapp_1021.feature.otherpicking.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.input.DropdownSelection
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.PickingStatus
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.SourceType

/**
 * 其他拣选筛选面板内容：上游类型与单据状态；骨架、标题和按钮由 FilterDrawer 提供。
 */
@Composable
fun OtherPickingFormFilter(
    filter: OtherPickingFilter,
    onChange: (OtherPickingFilter) -> Unit,
    onReset: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    FilterDrawer(
        error = null,
        onReset = onReset,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    ) {
        Text("上游类型", fontSize = 13.sp)
        DropdownSelection(
            options = SourceType.entries,
            selected = filter.sourceType,
            onSelect = { onChange(filter.copy(sourceType = it)) },
            label = { it.label },
            placeholder = "全部来源",
            allLabel = "全部来源",
            contentDescription = "Show source types"
        )
        Text("单据状态", fontSize = 13.sp)
        DropdownSelection(
            options = PickingStatus.entries,
            selected = filter.status,
            onSelect = { onChange(filter.copy(status = it)) },
            label = { it.label },
            placeholder = "全部状态",
            allLabel = "全部状态",
            contentDescription = "Show picking statuses"
        )
    }
}
