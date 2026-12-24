package com.hxb.myandroidapp_1021.core.ui.components.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.bar.OrderFilterRow
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 自定义条目内容的列表入口，滚动状态和条目事件由调用页面管理
 */
@Composable
fun <T> OrderList(
    orders: List<T>,
    listState: LazyListState,
    emptyText: String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(8.dp),
    key: ((T) -> Any)? = null,
    filterOptions: List<String> = emptyList(),
    selectedFilterIndex: Int = 0,
    onFilterChange: (Int) -> Unit = {},
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = 12.dp),
        state = listState,
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement
    ) {
        if (filterOptions.isNotEmpty()) {
            item {
                OrderFilterRow(
                    filterOptions = filterOptions,
                    selectedFilterIndex = selectedFilterIndex,
                    onFilterChange = onFilterChange,
                    countText = "共${orders.size}张"
                )
            }
        }
        if (header != null) {
            item { header() }
        }
        if (orders.isEmpty() && emptyText.isNotBlank()) {
            item {
                Text(
                    text = emptyText,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp)
                )
            }
        } else if (orders.isNotEmpty()) {
            items(orders, key = key, itemContent = itemContent)
        }
        if (footer != null) {
            item { footer() }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OrderListPreview() {
    ToolSystemPdaProjectTheme {
        OrderList(
            orders = listOf("单据 001", "单据 002"),
            listState = rememberLazyListState(),
            emptyText = "暂无单据"
        ) { order -> Text(order) }
    }
}
