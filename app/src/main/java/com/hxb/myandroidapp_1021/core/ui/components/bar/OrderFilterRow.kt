package com.hxb.myandroidapp_1021.core.ui.components.bar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.window.OverlayWindow
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 列表筛选行：状态下拉框和当前结果数量，筛选状态和数量由调用页面提供
 */
@Composable
fun OrderFilterRow(
    filterOptions: List<String>,
    selectedFilterIndex: Int,
    onFilterChange: (Int) -> Unit,
    countText: String,
    modifier: Modifier = Modifier,
    optionCounts: List<Int>? = null
) {
    var isDropdownExpanded by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                if (optionCounts == null) PaddingValues(16.dp, 8.dp) else PaddingValues(
                    12.dp,
                    6.dp
                )
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            Row(
                modifier = Modifier
                    .clickable { isDropdownExpanded = true }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = filterOptions[selectedFilterIndex],
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Show filter",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            OverlayWindow {
                DropdownMenu(
                    expanded = isDropdownExpanded,
                    onDismissRequest = { isDropdownExpanded = false },
                    modifier = Modifier.layout { measurable, constraints ->
                        val padding = 8.dp.roundToPx()
                        val menu = measurable.measure(constraints.offset(vertical = padding * 2))
                        layout(menu.width, menu.height - padding * 2) {
                            menu.placeRelative(0, -padding)
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    filterOptions.forEachIndexed { index, label ->
                        if (index > 0) {
                            HorizontalDivider()
                        }
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = label,
                                    fontSize = 14.sp,
                                    color = if (index == selectedFilterIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            trailingIcon = optionCounts?.let { counts ->
                                { Text(counts[index].toString(), fontSize = 12.sp) }
                            },
                            onClick = {
                                onFilterChange(index)
                                isDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }
        Text(
            text = countText,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OrderFilterRowPreview() {
    ToolSystemPdaProjectTheme {
        OrderFilterRow(
            filterOptions = listOf("全部", "待拣选"),
            selectedFilterIndex = 0,
            onFilterChange = {},
            countText = "共12张"
        )
    }
}
