package com.hxb.myandroidapp_1021.feature.stockdetail.presentation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.input.CalendarSelection
import com.hxb.myandroidapp_1021.core.ui.components.input.DropdownSelection
import com.hxb.myandroidapp_1021.core.ui.components.drawer.FilterDrawer
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.QualityStatus
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockDetailFilterState
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockStatus

/**
 * 库存明细筛选面板内容：库存状态、好坏件状态、仓库、货位、物资分类、物资描述和下次送检日期；骨架与按钮由 FilterDrawer 提供。
 * 物资分类选项由调用页面提供，null 表示“全部”。
 * 抽屉高度固定为屏幕的四分之三，避免筛选内容较少时抽屉高度跳动。
 */
@Composable
fun StockDetailFormFilter(
    filter: StockDetailFilterState,
    categoryOptions: List<String>,
    error: String?,
    onChange: (StockDetailFilterState) -> Unit,
    onReset: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    FilterDrawer(
        error = error,
        onReset = onReset,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        heightFraction = 0.75f
    ) {
        Text("库存状态", fontSize = 13.sp)
        DropdownSelection(
            options = StockStatus.entries,
            selected = filter.stockStatus,
            onSelect = { onChange(filter.copy(stockStatus = it)) },
            label = { it.label },
            contentDescription = "Show stock statuses"
        )
        Text("好坏件状态", fontSize = 13.sp)
        DropdownSelection(
            options = QualityStatus.entries,
            selected = filter.qualityStatus,
            onSelect = { onChange(filter.copy(qualityStatus = it)) },
            label = { it.label },
            contentDescription = "Show quality statuses"
        )
        Text("仓库", fontSize = 13.sp)
        OutlinedInputField(
            value = filter.warehouseName,
            onValueChange = { onChange(filter.copy(warehouseName = it)) },
            placeholder = "请输入仓库名称",
            modifier = Modifier.fillMaxWidth(),
            showSearchIcon = false,
            horizontalPadding = 0.dp
        )
        Text("货位", fontSize = 13.sp)
        OutlinedInputField(
            value = filter.locator,
            onValueChange = { onChange(filter.copy(locator = it)) },
            placeholder = "请输入货位",
            modifier = Modifier.fillMaxWidth(),
            showSearchIcon = false,
            horizontalPadding = 0.dp
        )
        Text("物资分类", fontSize = 13.sp)
        DropdownSelection(
            options = categoryOptions,
            selected = filter.category,
            onSelect = { onChange(filter.copy(category = it)) },
            contentDescription = "Show categories"
        )
        Text("物资描述", fontSize = 13.sp)
        OutlinedInputField(
            value = filter.materialDesc,
            onValueChange = { onChange(filter.copy(materialDesc = it)) },
            placeholder = "请输入物资描述",
            modifier = Modifier.fillMaxWidth(),
            showSearchIcon = false,
            horizontalPadding = 0.dp
        )
        Text("下次送检日期", fontSize = 13.sp)
        CalendarSelection(
            startDate = filter.startDate,
            endDate = filter.endDate,
            onStartDateSelect = { onChange(filter.copy(startDate = it)) },
            onEndDateSelect = { onChange(filter.copy(endDate = it)) }
        )
    }
}
