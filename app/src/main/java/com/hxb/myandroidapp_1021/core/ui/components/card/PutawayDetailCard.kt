package com.hxb.myandroidapp_1021.core.ui.components.card

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.row.PutawayDetailLine
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@Composable
fun PutawayDetailCard(
    description: String,
    rfid: String,
    itemCode: String,
    status: String,
    statusColor: Color,
    statusBackground: Color,
    containerColor: Color,
    borderColor: Color,
    warehouse: String,
    onClick: () -> Unit
) {
    val pulse = remember { Animatable(1f) }
    val initialStatus = remember { status }
    LaunchedEffect(status) {
        if (status != initialStatus) {
            pulse.snapTo(0f)
            pulse.animateTo(1f, tween(650))
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val t = pulse.value
                scaleX = if (t < 0.3f) 0.985f + t * 0.1f else 1f + 0.015f * (1f - t) / 0.7f
                scaleY = scaleX
            }
            .drawBehind {
                val t = pulse.value
                if (t < 1f) {
                    val spread = 7.dp.toPx() * t
                    drawRect(
                        statusColor.copy(alpha = 0.44f * (1f - t)),
                        Offset(-spread, -spread),
                        Size(size.width + spread * 2, size.height + spread * 2)
                    )
                }
            }
            .background(containerColor)
            .border(1.dp, borderColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = description,
                modifier = Modifier.weight(1f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                status,
                Modifier
                    .background(statusBackground)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                color = statusColor,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
        ProvideTextStyle(LocalTextStyle.current.copy(lineHeight = 18.sp)) {
            PutawayDetailLine("RFID", rfid)
            PutawayDetailLine("物资编码", itemCode)
            PutawayDetailLine("仓库", warehouse)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PutawayDetailCardPreview() {
    ToolSystemPdaProjectTheme {
        PutawayDetailCard(
            description = "绝缘扳手",
            rfid = "E2801191",
            itemCode = "001",
            status = "待上架",
            statusColor = AppColors.Primary,
            statusBackground = AppColors.PrimaryContainer,
            containerColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            warehouse = "工器具库",
            onClick = {}
        )
    }
}
