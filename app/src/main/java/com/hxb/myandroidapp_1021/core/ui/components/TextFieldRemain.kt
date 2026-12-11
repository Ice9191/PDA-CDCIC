package com.hxb.myandroidapp_1021.core.ui.components

import android.content.Context
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.text.method.PasswordTransformationMethod
import android.util.TypedValue
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.hxb.myandroidapp_1021.core.ui.common.inputFocusDismissal

/**
 * 原生 EditText 与 Compose 状态之间的同步载体，仅供 [TextFieldRemain] 内部使用。
 */
private class TextFieldRemainState {
    var value: String = ""
    var onValueChange: (String) -> Unit = {}
    var onFocusChanged: (Boolean) -> Unit = {}
    var syncing: Boolean = false
}

/**
 * 保留真实 IME 编辑会话的输入框：原生 EditText 提供编辑器 View，DecorationBox 保留 Material3 外观。
 * Compose 的 BasicTextField 换焦会结束文本输入会话并向 IME 给出空 EditorInfo，
 * 两个原生 View 之间换焦则由 Android IMM 直接切换真实编辑器，不产生空会话。
 * inputType 决定 IME 类型，obscureText 只决定掩码，两者独立，便于密码显隐时不重建编辑器。
 */
@Composable
fun TextFieldRemain(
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
    TextFieldRemain(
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

/**
 * 复用原生编辑会话，输入框的外观和尺寸由调用方提供。
 */
@Composable
internal fun TextFieldRemain(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    inputType: Int,
    interactionSource: MutableInteractionSource,
    forceAscii: Boolean = false,
    obscureText: Boolean = false,
    isError: Boolean = false,
    onFocusChanged: (Boolean) -> Unit = {},
    decorationBox: @Composable (@Composable () -> Unit) -> Unit
) {
    val state = remember { TextFieldRemainState() }
    var editor by remember { mutableStateOf<EditText?>(null) }
    val textColor =
        if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface

    Box(modifier.inputFocusDismissal(nativeEditor = editor)) {
        decorationBox {
            AndroidView(
                factory = { context ->
                    val focus = FocusInteraction.Focus()
                    EditText(context).apply {
                        editor = this
                        background = null
                        setPadding(0, 0, 0, 0)
                        isSingleLine = true
                        maxLines = 1
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                        this.inputType = inputType
                        if (forceAscii) imeOptions = imeOptions or EditorInfo.IME_FLAG_FORCE_ASCII
                        transformationMethod = if (obscureText) {
                            PasswordTransformationMethod.getInstance()
                        } else {
                            null
                        }
                        // 原生焦点驱动 DecorationBox 的聚焦描边，外观与 Compose TextField 一致。
                        // Unfocus 必须携带创建时的 Focus 实例，否则状态栏无法正确结束聚焦态。
                        setOnFocusChangeListener { view, focused ->
                            interactionSource.tryEmit(
                                if (focused) focus else FocusInteraction.Unfocus(focus)
                            )
                            state.onFocusChanged(focused)
                            if (!focused) {
                                // 原生编辑器之间换焦由系统 IMM 直接切换，不收键盘；
                                // 只有确认新焦点不是编辑器时才视为真正离开输入区并收起 IME。
                                view.post {
                                    if (view.rootView.findFocus()?.onCheckIsTextEditor() == true) {
                                        return@post
                                    }
                                    val token = view.windowToken
                                    view.clearFocus()
                                    val imm = view.context.getSystemService(
                                        Context.INPUT_METHOD_SERVICE
                                    ) as? InputMethodManager
                                    imm?.hideSoftInputFromWindow(token, 0)
                                }
                            }
                        }
                        addTextChangedListener(object : TextWatcher {
                            override fun beforeTextChanged(
                                s: CharSequence?,
                                start: Int,
                                count: Int,
                                after: Int
                            ) = Unit

                            override fun onTextChanged(
                                s: CharSequence?,
                                start: Int,
                                before: Int,
                                count: Int
                            ) = Unit

                            override fun afterTextChanged(s: Editable?) {
                                val text = s?.toString() ?: return
                                // 只有真实输入才上报；回填时由 syncing 拦截，避免与状态流形成循环。
                                if (state.syncing || text == state.value) return
                                state.value = text
                                state.onValueChange(text)
                            }
                        })
                    }
                },
                update = { editText ->
                    state.value = value
                    state.onValueChange = onValueChange
                    state.onFocusChanged = onFocusChanged
                    if (editText.text.toString() != value) {
                        state.syncing = true
                        val start = editText.selectionStart.coerceIn(0, value.length)
                        val end = editText.selectionEnd.coerceIn(0, value.length)
                        editText.setText(value)
                        editText.setSelection(start, end)
                        state.syncing = false
                    }
                    editText.setTextColor(textColor.toArgb())
                    val transformation = if (obscureText) {
                        PasswordTransformationMethod.getInstance()
                    } else {
                        null
                    }
                    if (editText.transformationMethod !== transformation) {
                        editText.transformationMethod = transformation
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
