package com.hxb.myandroidapp_1021.core.ui.components.card

import android.annotation.SuppressLint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.row.PutawayDetailLine
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun PutawayDetailCard(
    description: String,
    rfid: String,
    itemCode: String,
    status: String,
    warehouse: String,
    isScanned: Boolean,
    onClick: () -> Unit
) {
    val themeBlue = MaterialTheme.colorScheme.primary
    val borderColor by animateColorAsState(
        targetValue = if (isScanned) themeBlue else MaterialTheme.colorScheme.outlineVariant,
        label = "putawayCardBorder"
    )
    val lift by animateDpAsState(
        targetValue = if (isScanned) 2.dp else 0.dp,
        label = "putawayCardLift"
    )
    val elevation by animateDpAsState(
        targetValue = if (isScanned) 4.dp else 0.dp,
        label = "putawayCardElevation"
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = -lift),
        shape = RoundedCornerShape(0.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isScanned) 2.dp else 1.dp, borderColor),
        shadowElevation = elevation
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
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
                Button(
                    onClick = onClick,
                    modifier = Modifier
                        .height(28.dp)
                        .wrapContentWidth(),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = themeBlue)
                ) {
                    Text(
                        text = "查看详情",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            PutawayDetailLine("RFID", rfid)
            PutawayDetailLine("物资编码", itemCode)
            PutawayDetailLine("明细状态", status)
            PutawayDetailLine("仓库", warehouse)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PutawayDetailCardPreview() {
    ToolSystemPdaProjectTheme {
        PutawayDetailCard("绝缘手套", "RF001", "001", "待上架", "一号仓", true) {}
    }
}
