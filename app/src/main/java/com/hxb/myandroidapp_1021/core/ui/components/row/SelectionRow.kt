package com.hxb.myandroidapp_1021.core.ui.components.row

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hxb.myandroidapp_1021.core.ui.components.input.RequiredDropdown
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@Composable
fun <T> SelectionRow(
    title: String,
    value: T,
    options: List<T>,
    label: (T) -> String = { it.toString() },
    onSelect: (T) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, Modifier.weight(1f))
        Box(Modifier.weight(1f)) { RequiredDropdown(value, options, label, onSelect) }
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectionRowPreview() {
    ToolSystemPdaProjectTheme {
        SelectionRow("会话机制", "S1", listOf("S0", "S1")) {}
    }
}
