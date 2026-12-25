package com.hxb.myandroidapp_1021.core.ui.components.dialog

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.components.dialog.ConfirmDialog
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 确认关闭拣选单
 */
@Composable
fun ClosePickingOrderDialog(
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    ConfirmDialog(
        title = "关闭拣选单",
        confirmText = "确认关闭",
        onConfirm = onConfirm,
        onDismiss = onDismiss
    ) {
        Text(message)
    }
}

@Preview(showBackground = true)
@Composable
private fun ClosePickingOrderDialogPreview() {
    ToolSystemPdaProjectTheme {
        ClosePickingOrderDialog(
            message = "剩余3条未拣选明细将无法继续拣选，是否确认关闭？",
            onConfirm = {},
            onDismiss = {}
        )
    }
}
