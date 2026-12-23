package com.hxb.myandroidapp_1021.core.ui.components.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.common.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.card.OrderCard
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 接收任意订单类型，由调用页面提供展示字段和操作，不依赖具体业务或 ViewModel
 */
@Composable
fun <T> OrderCardList(
    orders: List<T>,
    listState: LazyListState,
    emptyText: String,
    title: (T) -> String,
    statusText: (T) -> String,
    fields: (T) -> List<DisplayField>,
    actionText: String,
    onActionClick: (T) -> Unit,
    modifier: Modifier = Modifier,
    filterOptions: List<String> = emptyList(),
    selectedFilterIndex: Int = 0,
    onFilterChange: (Int) -> Unit = {},
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    progress: ((T) -> OrderProgress)? = null
) {
    OrderList(
        orders = orders,
        listState = listState,
        emptyText = emptyText,
        modifier = modifier,
        header = header,
        footer = footer,
        filterOptions = filterOptions,
        selectedFilterIndex = selectedFilterIndex,
        onFilterChange = onFilterChange
    ) { order ->
        Column {
            OrderCard(
                title = title(order),
                status = statusText(order),
                fields = fields(order),
                progress = progress?.invoke(order),
                actionText = actionText,
                statusMaxLines = Int.MAX_VALUE,
                onAction = { onActionClick(order) }
            )
            HorizontalDivider(thickness = 8.dp, color = MaterialTheme.colorScheme.background)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OrderCardListPreview() {
    ToolSystemPdaProjectTheme {
        OrderCardList(
            orders = listOf("领用单 001"),
            listState = rememberLazyListState(),
            emptyText = "暂无单据",
            title = { it },
            statusText = { "待处理" },
            fields = { listOf(DisplayField("班组", "检修一班")) },
            actionText = "开始",
            onActionClick = {}
        )
    }
}
