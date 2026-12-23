package com.hxb.myandroidapp_1021.core.ui.components.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 让扫描列表占满控制栏下方的可用空间，并保留内外列表的滚动位置
 */
@Composable
fun ScanListViewport(
    header: @Composable () -> Unit,
    controls: @Composable () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    val listState = rememberLazyListState()
    // 高度随页签保存，重挂载首帧用上次有效高度，避免 0.dp 把已恢复的滚动位置钳回顶部
    var viewportHeight by rememberSaveable { mutableIntStateOf(0) }
    var controlsAndTabsHeight by rememberSaveable { mutableIntStateOf(0) }
    val density = LocalDensity.current

    val listScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset = available

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity
            ): Velocity =
                available
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().onSizeChanged { viewportHeight = it.height }
    ) {
        item {
            Column {
                header()
                HorizontalDivider(thickness = 8.dp, color = MaterialTheme.colorScheme.background)
                Column(Modifier.onSizeChanged { controlsAndTabsHeight = it.height }) {
                    controls()
                }
            }
        }
        item {
            val height = (viewportHeight - controlsAndTabsHeight).coerceAtLeast(0)
            content(
                Modifier.fillMaxWidth()
                    .height(with(density) { height.toDp() })
                    .nestedScroll(listScrollConnection)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScanListViewportPreview() {
    ToolSystemPdaProjectTheme {
        ScanListViewport(
            header = { Text("拣选单号  JX-001") },
            controls = { Text("全部 2    已拣选 1    未拣选 1") }
        ) { modifier ->
            Column(modifier) {
                Text("01  绝缘手套")
                Text("02  绝缘靴")
            }
        }
    }
}
