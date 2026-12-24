package com.hxb.myandroidapp_1021.core.ui.components.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hxb.myandroidapp_1021.core.ui.components.input.InputFocusDismissal
import com.hxb.myandroidapp_1021.core.ui.components.window.OverlayWindow
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 调用页面控制显示状态并处理确认和取消事件，弹窗只负责展示
 * dialogPadding 统一控制内容四周留白，默认比 Material3 AlertDialog 的 24dp 更紧凑
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmDialog(
    title: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = "确认",
    dismissText: String = "取消",
    confirmEnabled: Boolean = true,
    dismissEnabled: Boolean = true,
    dialogPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    OverlayWindow {
        BasicAlertDialog(
            onDismissRequest = { if (dismissEnabled) onDismiss() },
            modifier = modifier.wrapContentHeight()
        ) {
            InputFocusDismissal {
                Surface(
                    shape = RectangleShape,
                    color = Color.White,
                    tonalElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(dialogPadding)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        ProvideTextStyle(value = MaterialTheme.typography.bodyMedium) {
                            CompositionLocalProvider(
                                LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant
                            ) {
                                Box(modifier = Modifier.padding(bottom = 16.dp)) {
                                    content()
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                shape = RoundedCornerShape(4.dp),
                                onClick = onDismiss,
                                enabled = dismissEnabled
                            ) {
                                Text(
                                    dismissText,
                                    color = if (dismissEnabled) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        Color.Unspecified
                                    }
                                )
                            }
                            TextButton(
                                shape = RoundedCornerShape(4.dp),
                                onClick = onConfirm,
                                enabled = confirmEnabled
                            ) {
                                Text(
                                    confirmText,
                                    color = if (confirmEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        Color.Unspecified
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ConfirmDialogPreview() {
    ToolSystemPdaProjectTheme {
        ConfirmDialog(onConfirm = {}, onDismiss = {}, title = "确认提交") { Text("确认提交当前单据？") }
    }
}
