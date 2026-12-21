package com.hxb.myandroidapp_1021.core.ui.components.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hxb.myandroidapp_1021.core.ui.common.DisplayField
import com.hxb.myandroidapp_1021.core.ui.components.BottomButton
import com.hxb.myandroidapp_1021.core.ui.components.ConfirmDialog
import com.hxb.myandroidapp_1021.core.ui.components.ManualScanCard
import com.hxb.myandroidapp_1021.core.ui.components.OrderList
import com.hxb.myandroidapp_1021.core.ui.components.ScanTabs
import com.hxb.myandroidapp_1021.core.ui.components.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 人工拣选列表，按读签状态切换并批量确认选择。
 */
@Composable
fun <T> ManualPickingList(
    readList: List<T>,
    unreadList: List<T>,
    lineNo: (T) -> Int,
    title: (T) -> String,
    fields: (T) -> List<DisplayField>,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onConfirmToggleRead: (Set<Int>) -> Unit
) {
    val bgColor = MaterialTheme.colorScheme.background
    // 默认显示未拣选器具。
    var selectedTab by remember { mutableIntStateOf(1) }
    var selectedIds by remember(selectedTab) { mutableStateOf(emptySet<Int>()) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = "人工拣选",
                onBackClick = onBackClick,
                onHomeClick = onHomeClick
            )
        },
        bottomBar = {
            BottomButton(
                text = if (selectedTab == 0) "取消读取" else "人工读取",
                onClick = { showConfirmDialog = true },
                enabled = selectedIds.isNotEmpty()
            )
        }
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val tabLabels = listOf("已拣选 ${readList.size}", "未拣选 ${unreadList.size}")
            ScanTabs(
                labels = tabLabels,
                selectedIndex = selectedTab,
                onTabSelected = { selectedTab = it }
            )
            val visibleTools = if (selectedTab == 0) readList else unreadList

            OrderList(
                orders = visibleTools,
                listState = listState,
                emptyText = if (selectedTab == 0) "暂无已拣选工具" else "暂无未拣选工具",
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                key = { lineNo(it) }
            ) { tool ->
                val id = lineNo(tool)
                ManualScanCard(
                    title = title(tool),
                    lineLabel = "行号 ${id.toString().padStart(2, '0')}",
                    statusText = if (selectedTab == 0) "已拣选" else "未拣选",
                    isRead = selectedTab == 0,
                    fields = fields(tool),
                    selected = id in selectedIds,
                    onSelectedChange = { selected ->
                        selectedIds = if (selected) selectedIds + id else selectedIds - id
                    },
                    shape = RectangleShape,
                    containerColor = Color.White
                )
            }
        }
    }

    if (showConfirmDialog) {
        val toReadCount = unreadList.count { lineNo(it) in selectedIds }
        val toUnreadCount = readList.count { lineNo(it) in selectedIds }
        ConfirmDialog(
            title = "确认操作",
            onConfirm = {
                onConfirmToggleRead(selectedIds)
                selectedIds = emptySet()
                showConfirmDialog = false
            },
            onDismiss = { showConfirmDialog = false }
        ) {
            Column {
                if (toReadCount > 0) Text("人工读取 $toReadCount 件工具")
                if (toUnreadCount > 0) Text("取消读取 $toUnreadCount 件工具")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ManualPickingListPreview() {
    ToolSystemPdaProjectTheme {
        ManualPickingList(
            readList = listOf(1),
            unreadList = listOf(2, 3),
            lineNo = { it },
            title = { "绝缘手套 $it" },
            fields = { listOf(DisplayField("RFID编码", "RFID-00$it")) },
            onBackClick = {},
            onHomeClick = {},
            onConfirmToggleRead = {}
        )
    }
}
