package com.hxb.myandroidapp_1021.core.ui.components.input

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.window.OverlayWindow
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val FILTER_DATE_PATTERN = "yyyy-MM-dd"

/**
 * 通用日期区间选择控件：左右两个日历按钮分别选择开始和结束日期，只选一侧时按单边条件筛选
 * 选中日期按 yyyy-MM-dd 回填给调用页面，展开状态由内部按钮持有，不参与业务状态
 */
@Composable
fun CalendarSelection(
    startDate: String,
    endDate: String,
    onStartDateSelect: (String) -> Unit,
    onEndDateSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    startPlaceholder: String = "开始日期",
    endPlaceholder: String = "结束日期"
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DateFilterButton(
            value = startDate,
            placeholder = startPlaceholder,
            onSelect = onStartDateSelect,
            modifier = Modifier.weight(1f)
        )
        Text(
            "至",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        DateFilterButton(
            value = endDate,
            placeholder = endPlaceholder,
            onSelect = onEndDateSelect,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * 日期筛选按钮：外观与筛选面板输入框一致，点击弹出 Material 3 日历
 * 日历确认只把选中的日期按 yyyy-MM-dd 回填给调用页面，是否应用筛选仍由面板的「确定」决定
 */
@Composable
private fun DateFilterButton(
    value: String,
    placeholder: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }
    Row(
        modifier
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.background)
            .clickable { showPicker = true }
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = value.ifBlank { placeholder },
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            maxLines = 1,
            color = if (value.isBlank()) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
        Icon(
            imageVector = Icons.Default.DateRange,
            contentDescription = "Pick date",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
    if (showPicker) {
        OverlayWindow {
            val state = rememberDatePickerState(initialSelectedDateMillis = parseFilterDate(value))
            DatePickerDialog(
                onDismissRequest = { showPicker = false },
                confirmButton = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = DatePickerDefaults.colors().dividerColor)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = placeholder,
                                modifier = Modifier.weight(1f),
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            // 置空：清掉当前正在编辑的开始或结束日期，仍按取消关闭本次日历
                            TextButton(
                                shape = RoundedCornerShape(4.dp),
                                onClick = {
                                    onSelect("")
                                    showPicker = false
                                }
                            ) {
                                Text("置空", color = MaterialTheme.colorScheme.error)
                            }
                            TextButton(
                                shape = RoundedCornerShape(4.dp),
                                onClick = { showPicker = false }
                            ) {
                                Text("取消")
                            }
                            TextButton(
                                shape = RoundedCornerShape(4.dp),
                                enabled = state.selectedDateMillis != null,
                                onClick = {
                                    state.selectedDateMillis?.let { onSelect(formatFilterDate(it)) }
                                    showPicker = false
                                }
                            ) {
                                Text("确定")
                            }
                        }
                    }
                }
            ) {
                DatePicker(
                    state = state,
                    colors = DatePickerDefaults.colors(dividerColor = Color.Transparent),
                    title = null,
                    headline = null,
                    showModeToggle = false
                )
            }
        }
    }
}

// 日期选择器以 UTC 零点表示选中日期，读写时使用同一时区
private fun createFilterDateFormat(): SimpleDateFormat =
    SimpleDateFormat(FILTER_DATE_PATTERN, Locale.ROOT).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }

private fun formatFilterDate(
    millis: Long
): String = createFilterDateFormat().format(Date(millis))

private fun parseFilterDate(
    date: String
): Long? {
    if (date.isBlank()) return null
    return runCatching { createFilterDateFormat().parse(date)?.time }.getOrNull()
}

@Preview(showBackground = true)
@Composable
private fun CalendarSelectionPreview() {
    ToolSystemPdaProjectTheme {
        CalendarSelection(
            startDate = "2026-12-01",
            endDate = "2026-12-20",
            onStartDateSelect = {},
            onEndDateSelect = {}
        )
    }
}
