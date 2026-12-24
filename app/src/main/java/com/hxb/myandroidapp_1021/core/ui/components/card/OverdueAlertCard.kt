package com.hxb.myandroidapp_1021.core.ui.components.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 单条告警卡片：摘要字段常显，详情字段与告警内容框随展开显示；条目高度由文本长度决定
 */
@Composable
fun OverdueAlertCard(
    alarmId: String,
    handleStatus: String?,
    materialDesc: String?,
    borrower: String?,
    rfidCode: String,
    shouldReturnTime: String?,
    overdueDays: Int?,
    alarmType: String,
    workOrderNo: String?,
    borrowNo: String?,
    materialCode: String,
    borrowTime: String?,
    happenTime: String?,
    alarmContent: String?,
    expanded: Boolean,
    onToggleExpanded: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                alarmId.ifBlank { "未提供" },
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    handleStatus?.takeIf { it.isNotBlank() } ?: "未提供",
                    modifier = Modifier
                        .widthIn(max = 96.dp)
                        .padding(end = 8.dp),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(
                    onClick = onToggleExpanded,
                    modifier = Modifier
                        .height(30.dp)
                        .wrapContentWidth(),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        if (expanded) "收起" else "展开",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 1.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            OverdueAlertField("器具名称", materialDesc)
            OverdueAlertField("借用人", borrower)
            OverdueAlertField("RFID 编码", rfidCode)
            OverdueAlertField("应还时间", shouldReturnTime)
            OverdueAlertField(
                "超期天数",
                overdueDays?.let { "$it 天" },
                color = MaterialTheme.colorScheme.error
            )
        }
        if (expanded) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 1.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                OverdueAlertField("告警类型", alarmType)
                OverdueAlertField("工单号", workOrderNo)
                OverdueAlertField("借用单号", borrowNo)
                OverdueAlertField("物资编码", materialCode)
                OverdueAlertField("借出时间", borrowTime)
                OverdueAlertField("发生时间", happenTime)
                OverdueAlertField("处理状态", handleStatus)
                AlarmContentRow("告警内容", alarmContent)
            }
        }
    }
}

/**
 * 按可用宽度分配标签和值的空间，长文本自动换行，不按模拟数据限制行数或条目高度
 */
@Composable
private fun OverdueAlertField(
    label: String,
    value: String?,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            label,
            modifier = Modifier.alignByBaseline(),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value?.takeIf { it.isNotBlank() } ?: "未提供",
            modifier = Modifier
                .weight(1f)
                .alignByBaseline(),
            fontSize = 13.sp,
            textAlign = TextAlign.End,
            color = color
        )
    }
}

/**
 * 告警内容只读展示行：右侧边框铺满剩余宽度，与左侧标签留出间距，高度随内容行数自动增减
 */
@Composable
private fun AlarmContentRow(label: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 32.dp)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            val displayText = value?.takeIf { it.isNotBlank() }
            Text(
                text = displayText ?: "未提供",
                fontSize = 13.sp,
                color = if (displayText != null) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OverdueAlertCardPreview() {
    ToolSystemPdaProjectTheme {
        OverdueAlertCard(
            alarmId = "A001",
            handleStatus = "待处理",
            materialDesc = "扳手",
            borrower = "张三",
            rfidCode = "R001",
            shouldReturnTime = null,
            overdueDays = 3,
            alarmType = "超期未还",
            workOrderNo = null,
            borrowNo = null,
            materialCode = "M001",
            borrowTime = null,
            happenTime = null,
            alarmContent = null,
            expanded = true,
            onToggleExpanded = {}
        )
    }
}
