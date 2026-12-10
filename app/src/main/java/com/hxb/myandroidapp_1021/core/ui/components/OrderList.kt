package com.hxb.myandroidapp_1021.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.core.ui.common.DisplayField

data class OrderProgress(val label: String, val completed: Int, val total: Int)

/**
 * 接收任意订单类型，由调用页面提供展示字段和操作，不依赖具体业务或 ViewModel。
 */
@Composable
fun <T> OrderList(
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
    val themeBlue = MaterialTheme.colorScheme.primary
    val textDark = MaterialTheme.colorScheme.onSurface
    val textGray = MaterialTheme.colorScheme.onSurfaceVariant
    val pageBg = MaterialTheme.colorScheme.background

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
                    text = title(order),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = statusText(order),
                        fontSize = 13.sp,
                        color = themeBlue,
                        modifier = Modifier.padding(end = 8.dp)
                    )

                    Button(
                        onClick = { onActionClick(order) },
                        modifier = Modifier
                            .height(30.dp)
                            .wrapContentWidth(),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = themeBlue)
                    ) {
                        Text(
                            text = actionText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

            Column(
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 1.dp
                ),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                fields(order).forEach { field ->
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
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .alignByBaseline()
                        )
                    }
                }
                progress?.invoke(order)?.let { itemProgress ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 0.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${itemProgress.label} ${itemProgress.completed}/${itemProgress.total}",
                            fontSize = 13.sp,
                            color = textGray
                        )
                        LinearProgressIndicator(
                            progress = {
                                if (itemProgress.total > 0) {
                                    (itemProgress.completed.toFloat() / itemProgress.total).coerceIn(
                                        0f,
                                        1f
                                    )
                                } else {
                                    0f
                                }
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
            }

            HorizontalDivider(thickness = 8.dp, color = pageBg)
        }
    }
}

/**
 * 自定义条目内容的列表入口，滚动状态和条目事件由调用页面管理。
 */
@Composable
fun <T> OrderList(
    orders: List<T>,
    listState: LazyListState,
    emptyText: String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    key: ((T) -> Any)? = null,
    filterOptions: List<String> = emptyList(),
    selectedFilterIndex: Int = 0,
    onFilterChange: (Int) -> Unit = {},
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    LazyColumn(
        modifier = modifier,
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
