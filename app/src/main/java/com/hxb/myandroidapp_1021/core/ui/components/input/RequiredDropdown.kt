package com.hxb.myandroidapp_1021.core.ui.components.input

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@Composable
fun <T> RequiredDropdown(
    value: T,
    options: List<T>,
    label: (T) -> String = { it.toString() },
    onSelect: (T) -> Unit
) {
    DropdownSelection(
        options = options,
        selected = value,
        label = label,
        onSelect = { it?.let(onSelect) },
        allLabel = null
    )
}

@Preview(showBackground = true)
@Composable
private fun RequiredDropdownPreview() {
    ToolSystemPdaProjectTheme {
        RequiredDropdown("S1", listOf("S0", "S1")) {}
    }
}
