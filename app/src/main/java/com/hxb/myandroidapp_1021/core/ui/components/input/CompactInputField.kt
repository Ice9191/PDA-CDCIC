package com.hxb.myandroidapp_1021.core.ui.components.input

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@Composable
fun CompactInputField(
    value: String,
    placeholder: String,
    type: KeyboardType,
    keepKeyboardOnFocusChange: Boolean = false,
    onChange: (String) -> Unit
) {
    OutlinedInputField(
        value = value,
        onValueChange = onChange,
        placeholder = placeholder,
        showSearchIcon = false,
        horizontalPadding = 0.dp,
        keyboardOptions = KeyboardOptions(keyboardType = type),
        keepKeyboardOnFocusChange = keepKeyboardOnFocusChange
    )
}

@Preview(showBackground = true)
@Composable
private fun CompactInputFieldPreview() {
    ToolSystemPdaProjectTheme {
        CompactInputField("3", "", KeyboardType.Number) {}
    }
}
