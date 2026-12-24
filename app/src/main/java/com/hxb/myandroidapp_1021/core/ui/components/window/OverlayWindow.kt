package com.hxb.myandroidapp_1021.core.ui.components.window

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

val LocalNavigationInputLocked = compositionLocalOf { false }

@Composable
fun OverlayWindow(content: @Composable () -> Unit) {
    if (LocalNavigationInputLocked.current) return

    content()
}

@Preview(showBackground = true)
@Composable
private fun OverlayWindowPreview() {
    ToolSystemPdaProjectTheme {
        OverlayWindow { Text("窗口内容") }
    }
}
