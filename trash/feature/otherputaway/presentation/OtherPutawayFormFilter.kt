package com.hxb.myandroidapp_1021.feature.otherputaway.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.input.DropdownSelection
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.PutawayStatus
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.SourceType

/**
 * 其他上架筛选面板内容：上游类型与单据状态；骨架、标题和按钮由 FilterDrawer 提供，高度随内容变化。
 */
@Composable
fun OtherPutawayFormFilter(
    filter: OtherPutawayFilter,
    onChange: (OtherPutawayFilter) -> Unit,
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
            selected = filter.upstreamType,
            onSelect = { onChange(filter.copy(upstreamType = it)) },
            label = { it.label },
            placeholder = "全部来源",
            allLabel = "全部来源",
            contentDescription = "Show upstream types"
        )
        Text("单据状态", fontSize = 13.sp)
        DropdownSelection(
            options = PutawayStatus.entries,
            selected = filter.status,
            onSelect = { onChange(filter.copy(status = it)) },
            label = { it.label },
            placeholder = "全部状态",
            allLabel = "全部状态",
            contentDescription = "Show putaway statuses"
        )
    }
}
