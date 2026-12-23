package com.hxb.myandroidapp_1021.core.ui.components.section

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@Composable
fun DashboardSection(content: @Composable (Int) -> Unit) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // 每列预留六个汉字的宽度，窄屏或大字体时减少列数
        val minWidth = with(LocalDensity.current) { 84.sp.toDp() }
        val columns = (maxWidth / minWidth).toInt().coerceIn(1, 3)
        Column { content(columns) }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardSectionPreview() {
    ToolSystemPdaProjectTheme {
        DashboardSection { Text("库存管理") }
    }
}
