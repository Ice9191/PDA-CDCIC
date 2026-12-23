package com.hxb.myandroidapp_1021.core.ui.components.input

import android.text.InputType
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 保留真实 IME 编辑会话的输入框：原生 EditText 提供编辑器 View，DecorationBox 保留 Material3 外观
 * Compose 的 BasicTextField 换焦会结束文本输入会话并向 IME 给出空 EditorInfo，
 * 两个原生 View 之间换焦则由 Android IMM 直接切换真实编辑器，不产生空会话
 * inputType 决定 IME 类型，obscureText 只决定掩码，两者独立，便于密码显隐时不重建编辑器
 */
@Composable
fun KeyboardPreservingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    inputType: Int = InputType.TYPE_CLASS_TEXT,
    obscureText: Boolean = false,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
    onFocusChanged: (Boolean) -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }
    NativeTextEditor(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.heightIn(min = 56.dp),
        inputType = inputType,
        interactionSource = interactionSource,
        obscureText = obscureText,
        isError = isError,
        onFocusChanged = onFocusChanged
    ) { innerTextField ->
        OutlinedTextFieldDefaults.DecorationBox(
            value = value,
            innerTextField = innerTextField,
            enabled = true,
            singleLine = true,
            visualTransformation = VisualTransformation.None,
            interactionSource = interactionSource,
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            supportingText = supportingText,
            isError = isError,
            colors = colors,
            container = {
                OutlinedTextFieldDefaults.Container(
                    enabled = true,
                    isError = isError,
                    interactionSource = interactionSource,
                    colors = colors,
                    shape = RoundedCornerShape(4.dp)
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun KeyboardPreservingTextFieldPreview() {
    ToolSystemPdaProjectTheme {
        KeyboardPreservingTextField(value = "检修一班", onValueChange = {})
    }
}
