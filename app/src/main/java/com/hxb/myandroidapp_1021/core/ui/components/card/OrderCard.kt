package com.hxb.myandroidapp_1021.core.ui.components.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.common.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.button.OrderActionButton
import com.hxb.myandroidapp_1021.core.ui.components.progress.OrderProgressBar
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@Composable
fun OrderCard(
    title: String,
    status: String,
    fields: List<DisplayField>,
    progress: OrderProgress? = null,
    actionText: String? = null,
    enabled: Boolean = true,
    statusMaxLines: Int = 1,
    statusColor: Color = MaterialTheme.colorScheme.primary,
    statusBackground: Color? = null,
    outlinedAction: Boolean = false,
    onClick: (() -> Unit)? = null,
    onAction: () -> Unit = {}
) {
    val textDark = MaterialTheme.colorScheme.onSurface
    val textGray = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = textDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = status,
                    fontSize = 13.sp,
                    color = statusColor,
                    modifier = if (statusBackground == null) Modifier else Modifier
                        .background(statusBackground)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    maxLines = statusMaxLines
                )
                if (actionText != null) {
                    OrderActionButton(
                        text = actionText,
                        enabled = enabled,
                        outlined = outlinedAction,
                        modifier = Modifier
                            .height(30.dp)
                            .wrapContentWidth(),
                        onClick = onAction
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 1.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            fields.forEach { field ->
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
            progress?.let { OrderProgressBar(it) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OrderCardPreview() {
    ToolSystemPdaProjectTheme {
        OrderCard(
            title = "领用单 001",
            status = "进行中",
            fields = listOf(DisplayField("班组", "检修一班")),
            progress = OrderProgress("完成进度", 3, 10),
            actionText = "继续"
        )
    }
}
