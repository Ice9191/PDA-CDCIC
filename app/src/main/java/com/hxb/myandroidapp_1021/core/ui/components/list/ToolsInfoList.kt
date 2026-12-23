package com.hxb.myandroidapp_1021.core.ui.components.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.common.model.ToolInfoRow
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 只展示传入的工器具行数据，滚动与业务状态由调用页面管理
 */
@Composable
fun ToolsInfoList(
    rows: List<ToolInfoRow>,
    modifier: Modifier = Modifier,
    title: String = "工器具信息",
    valueTitle: String = "数量"
) {
    val textDark = MaterialTheme.colorScheme.onSurface
    val textGray = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textGray
            )
            Text(
                valueTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textGray
            )
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

        rows.forEachIndexed { index, row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // RFID 与名称显式间隔 1.dp；去掉继承的显式行高后可自然换行
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        row.rfid,
                        style = LocalTextStyle.current.copy(lineHeight = TextUnit.Unspecified),
                        fontSize = 14.sp,
                        color = textDark
                    )
                    if (row.name.isNotBlank()) {
                        Text(
                            row.name,
                            style = LocalTextStyle.current.copy(lineHeight = TextUnit.Unspecified),
                            fontSize = 13.sp,
                            color = textGray
                        )
                    }
                }
                Text(
                    row.value ?: "${row.quantity}",
                    fontSize = 14.sp,
                    color = row.valueColor ?: textDark
                )
            }
            // 只在相邻数据项之间画线，末项下方不画，避免与抽屉操作区分隔线叠加
            if (index < rows.lastIndex) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ToolsInfoListPreview() {
    ToolSystemPdaProjectTheme {
        ToolsInfoList(rows = listOf(ToolInfoRow(rfid = "RF001", name = "扳手", quantity = 2)))
    }
}
