package com.hxb.myandroidapp_1021.core.ui.components.bar

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 筛选入口与当前结果数量
 */
@Composable
fun FilterCountBar(
    count: Int,
    onFilterClick: () -> Unit,
    total: Int? = null
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onFilterClick, shape = RoundedCornerShape(4.dp)) {
            Text("筛选")
        }
        Text(
            if (total == null) "已显示 $count 条" else "已加载 $count / $total 条",
            Modifier.weight(1f),
            textAlign = TextAlign.End,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FilterCountBarPreview() {
    ToolSystemPdaProjectTheme {
        FilterCountBar(count = 12, onFilterClick = {})
    }
}
