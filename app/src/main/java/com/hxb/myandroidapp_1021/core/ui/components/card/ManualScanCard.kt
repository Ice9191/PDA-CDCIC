package com.hxb.myandroidapp_1021.core.ui.components.card

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 单张工具卡片；选中状态由页面持有，组件只上报选择事件并展示选中动画
 */
@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun ManualScanCard(
    title: String,
    lineLabel: String,
    statusText: String,
    isRead: Boolean,
    fields: List<DisplayField>,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    val themeBlue = MaterialTheme.colorScheme.primary
    val textGray = MaterialTheme.colorScheme.onSurfaceVariant
    val lift by animateDpAsState(if (selected) 2.dp else 0.dp, label = "cardLift")
    val selectionModifier = Modifier.toggleable(
        value = selected,
        role = Role.Checkbox,
        onValueChange = onSelectedChange
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .offset(y = -lift),
        shape = shape,
        color = containerColor,
        border = if (selected) BorderStroke(2.dp, themeBlue) else null,
        shadowElevation = lift * 2
    ) {
        Column(
            modifier = selectionModifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lineLabel,
                    fontSize = 12.sp,
                    color = textGray
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isRead) AppColors.ReadBackground else AppColors.UnreadBackground
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(
                            horizontal = 8.dp,
                            vertical = 2.dp
                        ),
                        fontSize = 11.sp,
                        color = if (isRead) AppColors.ReadText else AppColors.UnreadText
                    )
                }
            }
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            fields.forEach { field ->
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

@Preview(showBackground = true)
@Composable
private fun ManualScanCardPreview() {
    ToolSystemPdaProjectTheme {
        ManualScanCard(
            title = "扭矩扳手",
            lineLabel = "第 1 行",
            statusText = "未读取",
            isRead = false,
            fields = listOf(DisplayField("规格", "20–100 N·m")),
            selected = false,
            onSelectedChange = {}
        )
    }
}
