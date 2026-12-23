package com.hxb.myandroidapp_1021.core.ui.components.input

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import com.hxb.myandroidapp_1021.core.ui.common.inputFocusDismissal
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 原生 EditText 与 Compose 状态之间的同步载体，仅供 [NativeTextEditor] 内部使用
 */
private class NativeEditorState {
    var value: String = ""
    var onValueChange: (String) -> Unit = {}
    var onFocusChanged: (Boolean) -> Unit = {}
    var syncing: Boolean = false
}

/**
 * 复用原生编辑会话，输入框的外观和尺寸由调用方提供
 */
@Composable
fun NativeTextEditor(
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
    val state = remember { NativeEditorState() }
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
                        // 原生焦点驱动 DecorationBox 的聚焦描边，外观与 Compose TextField 一致
                        // Unfocus 必须携带创建时的 Focus 实例，否则状态栏无法正确结束聚焦态
                        setOnFocusChangeListener { view, focused ->
                            interactionSource.tryEmit(
                                if (focused) focus else FocusInteraction.Unfocus(focus)
                            )
                            state.onFocusChanged(focused)
                            if (!focused) {
                                // 原生编辑器之间换焦由系统 IMM 直接切换，不收键盘；
                                // 只有确认新焦点不是编辑器时才视为真正离开输入区并收起 IME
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

                            override fun afterTextChanged(
                                s: Editable?
                            ) {
                                val text = s?.toString() ?: return
                                // 只有真实输入才上报；回填时由 syncing 拦截，避免与状态流形成循环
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

@Preview(showBackground = true)
@Composable
private fun NativeTextEditorPreview() {
    ToolSystemPdaProjectTheme {
        NativeTextEditor(
            value = "A-01",
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            inputType = InputType.TYPE_CLASS_TEXT,
            interactionSource = remember { MutableInteractionSource() }
        ) { editor -> editor() }
    }
}
