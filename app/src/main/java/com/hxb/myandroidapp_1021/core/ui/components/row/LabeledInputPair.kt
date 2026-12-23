package com.hxb.myandroidapp_1021.core.ui.components.row

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@Composable
fun LabeledInputPair(
    leftTitle: String,
    rightTitle: String,
    left: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    right: @Composable () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(leftTitle, Modifier.weight(1f), fontSize = 14.sp)
        Text(rightTitle, Modifier.weight(1f), fontSize = 14.sp)
    }
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.weight(1f)) { left() }
        Box(Modifier.weight(1f)) { right() }
    }
}

@Preview(showBackground = true)
@Composable
private fun LabeledInputPairPreview() {
    ToolSystemPdaProjectTheme {
        LabeledInputPair("次数", "时间", { Text("3") }) { Text("1 秒") }
    }
}
