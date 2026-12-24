package com.hxb.myandroidapp_1021.core.ui.components.tab

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hxb.myandroidapp_1021.core.ui.components.animation.ScanFeedback
import com.hxb.myandroidapp_1021.core.ui.enums.ScanTab
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 标签、当前选中项由页面传入，点击只上报索引
 */
@Composable
fun ScanTabs(
    labels: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    feedback: ScanFeedback? = null
) {
    val themeBlue = MaterialTheme.colorScheme.primary
    val textGray = MaterialTheme.colorScheme.onSurfaceVariant
    SecondaryTabRow(
        modifier = modifier,
        selectedTabIndex = selectedIndex,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = themeBlue,
        indicator = {
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(selectedIndex),
                color = themeBlue
            )
        },
        divider = {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    ) {
        labels.forEachIndexed { index, label ->
            Tab(
                selected = selectedIndex == index,
                onClick = { onTabSelected(index) },
                text = {
                    Text(
                        text = label,
                        modifier = if (index == ScanTab.Read.ordinal && feedback != null) {
                            Modifier.graphicsLayer {
                                val scale = 1f + feedback.pulse.value * 0.1f
                                scaleX = scale
                                scaleY = scale
                            }
                        } else Modifier,
                        color = if (selectedIndex == index) themeBlue else textGray,
                        fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScanTabsPreview() {
    ToolSystemPdaProjectTheme {
        ScanTabs(labels = listOf("全部", "已读取", "未读取"), selectedIndex = 0, onTabSelected = {})
    }
}
