package com.hxb.myandroidapp_1021.core.ui.components.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.model.DisplayField
import com.hxb.myandroidapp_1021.core.ui.model.OrderProgress
import com.hxb.myandroidapp_1021.core.ui.components.button.BottomButton
import com.hxb.myandroidapp_1021.core.ui.components.window.OverlayWindow
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 详情抽屉，只展示页面传入的数据；遮罩、返回键及关闭按钮上报同一关闭事件
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailBottomDrawer(
    title: String,
    status: String,
    fields: List<DisplayField>,
    heading: String,
    fieldColor: (DisplayField) -> Color = { Color.Unspecified },
    progress: OrderProgress? = null,
    statusColor: Color = MaterialTheme.colorScheme.primary,
    statusBackground: Color? = null,
    outlinedAction: Boolean = false,
    actionText: String = "关闭",
    onAction: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    OverlayWindow {
        val drawerModifier = if (progress == null) Modifier else {
            val windowHeight = LocalWindowInfo.current.containerSize.height
            Modifier.heightIn(max = with(LocalDensity.current) { windowHeight.toDp() * 0.9f })
        }

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetGesturesEnabled = false,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            dragHandle = null
        ) {
            Column(drawerModifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        heading,
                        Modifier.weight(1f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss, shape = RoundedCornerShape(4.dp)) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = if (progress == null) 16.dp else 12.dp)
                ) {
                    Row(
                        Modifier
                            .padding(vertical = if (progress == null) 12.dp else 8.dp)
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(4.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(title, Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(
                            status,
                            modifier = if (statusBackground == null) Modifier else Modifier
                                .background(statusBackground)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            fontSize = 13.sp,
                            color = statusColor
                        )
                    }
                    fields.forEach { field ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = if (progress == null) 4.dp else 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (progress == null) 16.dp else 12.dp)
                        ) {
                            Text(
                                field.label,
                                Modifier
                                    .weight(0.36f)
                                    .alignByBaseline(),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                field.value,
                                Modifier
                                    .weight(0.64f)
                                    .alignByBaseline(),
                                fontSize = 13.sp,
                                textAlign = if (progress == null) TextAlign.End else TextAlign.Start,
                                color = fieldColor(field)
                            )
                        }
                        if (progress == null) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(
                                    alpha = 0.5f
                                )
                            )
                        }
                    }
                    if (progress != null) {
                        HorizontalDivider(Modifier.padding(top = 8.dp))
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                progress.label,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("${progress.completed} / ${progress.total}", fontSize = 13.sp)
                        }
                        LinearProgressIndicator(
                            progress = { progress.fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .height(6.dp),
                            color = AppColors.Progress,
                            trackColor = AppColors.UnreadBackground,
                            gapSize = 0.dp,
                            drawStopIndicator = {}
                        )
                    }
                }
                if (progress != null) HorizontalDivider()
                BottomButton(
                    text = actionText,
                    onClick = onAction ?: onDismiss,
                    outlined = outlinedAction
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailBottomDrawerPreview() {
    ToolSystemPdaProjectTheme {
        DetailBottomDrawer("扳手", "在库", listOf(DisplayField("货位", "A01")), "库存详情") {}
    }
}
