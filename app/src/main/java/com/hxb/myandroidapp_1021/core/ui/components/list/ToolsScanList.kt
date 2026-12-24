package com.hxb.myandroidapp_1021.core.ui.components.list

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.components.animation.ScanFeedback
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 展示任意工具类型，字段和读取状态由调用页面映射
 * 传入 selectedTool 与 onItemClick 时卡片可点击选中，badge 用于展示好坏件等标记
 * 状态胶囊默认按读取状态着色；传入 statusContentColor/statusContainerColor 可按业务状态覆盖
 * listState 由页面传入时，页面往返后仍保留内层列表的滚动位置
 */
@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun <T> ToolsScanList(
    tools: List<T>,
    key: (T) -> Int,
    title: (T) -> String,
    lineLabel: (T) -> String,
    statusText: (T) -> String,
    isRead: (T) -> Boolean,
    fields: (T) -> List<DisplayField>,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    selectedTool: T? = null,
    onItemClick: ((T) -> Unit)? = null,
    badge: ((T) -> String?)? = null,
    statusContentColor: ((T) -> Color?)? = null,
    statusContainerColor: ((T) -> Color?)? = null,
    listState: LazyListState = rememberLazyListState(),
    feedback: ScanFeedback? = null
) {
    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(tools, key = key) { tool ->
            val picked = isRead(tool)
            val highlight = feedback?.highlights?.get(key(tool))
            val selected = selectedTool != null && selectedTool == tool
            val lift by animateDpAsState(if (selected) 2.dp else 0.dp, label = "toolCardLift")
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = -lift)
                    .then(
                        if (onItemClick != null) Modifier.clickable { onItemClick(tool) }
                        else Modifier
                    ),
                shape = shape,
                color = containerColor,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                shadowElevation = lift * 2
            ) {
                Column(
                    modifier = Modifier
                        .drawBehind {
                            if (highlight != null) {
                                drawRect(AppColors.ReadBackground, alpha = highlight.value)
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    ScanItemHeader(
                        lineLabel = lineLabel(tool),
                        statusText = statusText(tool),
                        isRead = picked,
                        statusContainerColor = statusContainerColor?.invoke(tool),
                        statusContentColor = statusContentColor?.invoke(tool)
                    )
                    ScanItemTitle(title(tool), badge?.invoke(tool))
                    fields(tool).forEach { field ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = field.label,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = field.value,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.padding(start = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScanItemHeader(
    lineLabel: String,
    statusText: String,
    isRead: Boolean,
    statusContainerColor: Color?,
    statusContentColor: Color?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = lineLabel,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = statusContainerColor
                ?: if (isRead) AppColors.ReadBackground else AppColors.UnreadBackground
        ) {
            Text(
                text = statusText,
                modifier = Modifier.padding(
                    horizontal = 8.dp,
                    vertical = 2.dp
                ),
                fontSize = 11.sp,
                color = statusContentColor
                    ?: if (isRead) AppColors.ReadText else AppColors.UnreadText
            )
        }
    }
}

@Composable
private fun ScanItemTitle(
    title: String,
    badge: String?
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        badge?.let { label ->
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    text = label,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 0.dp)
                        .widthIn(min = 40.dp),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ToolsScanListPreview() {
    ToolSystemPdaProjectTheme {
        ToolsScanList(
            tools = listOf(1, 2),
            key = { it },
            title = { "扳手" },
            lineLabel = { "第 $it 行" },
            statusText = { if (it == 1) "已读取" else "未读取" },
            isRead = { it == 1 },
            fields = { listOf(DisplayField("RFID", "RF00$it")) }
        )
    }
}
