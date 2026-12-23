package com.hxb.myandroidapp_1021.core.ui.components.card

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.common.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.button.OrderActionButton
import com.hxb.myandroidapp_1021.core.ui.components.progress.OrderProgressBar
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 支持选中高亮的单据卡片
 */
@Composable
fun SelectableOrderCard(
    title: String,
    fields: List<DisplayField>,
    closed: Boolean,
    selected: Boolean,
    statusField: DisplayField,
    progress: OrderProgress,
    onSelect: () -> Unit,
    action: @Composable () -> Unit
) {
    val lift by animateDpAsState(if (selected) 2.dp else 0.dp, label = "orderCardLift")
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().background(colors.background)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, -lift.roundToPx()) }
                .toggleable(
                    value = selected,
                    role = Role.Checkbox,
                    onValueChange = { onSelect() }
                ),
            color = colors.surface,
            border = if (selected) BorderStroke(2.dp, colors.primary) else null,
            shadowElevation = lift * 2
        ) {
            Column {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 1.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Text(
                        text = statusField.value,
                        fontSize = 13.sp,
                        color = if (closed) colors.error else colors.primary
                    )
                    action()
                }
                HorizontalDivider(color = colors.outlineVariant)
                Column(
                    Modifier.padding(horizontal = 16.dp, vertical = 1.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    fields.forEach { field ->
                        OrderFieldRow(field, closed && field == statusField)
                    }
                    OrderProgressBar(progress)
                }
            }
        }
        HorizontalDivider(thickness = 8.dp, color = colors.background)
    }
}

@Composable
private fun OrderFieldRow(
    field: DisplayField,
    highlight: Boolean
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = field.label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alignByBaseline()
        )
        Text(
            text = field.value,
            fontSize = 13.sp,
            color = if (highlight) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).alignByBaseline(),
            textAlign = TextAlign.End
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectableOrderCardPreview() {
    ToolSystemPdaProjectTheme {
        val status = DisplayField("单据状态", "部分拣选")
        SelectableOrderCard(
            title = "JX-001",
            statusField = status,
            selected = false,
            closed = false,
            fields = listOf(DisplayField("借用单号", "JY-001"), status),
            progress = OrderProgress("拣选进度", 3, 10),
            onSelect = {}
        ) {
            OrderActionButton(text = "开始拣选", enabled = true, onClick = {})
        }
    }
}
