package com.hxb.myandroidapp_1021.core.ui.components.input

import android.view.View
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

private class InputFocusTarget {
    var coordinates: LayoutCoordinates? = null

    // 在根布局坐标系中判断，按下和抬起都在输入框外才算外部点击
    fun isOutside(host: LayoutCoordinates, down: Offset, up: Offset): Boolean {
        val field = coordinates ?: return false
        if (!host.isAttached || !field.isAttached) return false

        val bounds = field.boundsInRoot()
        return !bounds.contains(host.localToRoot(down)) &&
                !bounds.contains(host.localToRoot(up))
    }
}

private class InputFocusOwner {
    var focusedField: InputFocusTarget? = null
        private set

    // 旧输入框的失焦回调可能晚到，不能清除新输入框的焦点记录
    fun updateFocus(field: InputFocusTarget, focused: Boolean) {
        if (focused) {
            focusedField = field
        } else if (focusedField === field) {
            focusedField = null
        }
    }
}

private val LocalInputFocusOwner = compositionLocalOf<InputFocusOwner?> { null }

/**
 * 点击输入框外部时清除焦点，每个窗口只放一个容器，弹窗和抽屉各自接入
 */
@Composable
fun InputFocusDismissal(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val owner = remember { InputFocusOwner() }
    val host = remember { InputFocusTarget() }
    val focusManager = LocalFocusManager.current
    CompositionLocalProvider(LocalInputFocusOwner provides owner) {
        Box(
            modifier = modifier
                .onGloballyPositioned { host.coordinates = it }
                .pointerInput(owner) {
                    awaitEachGesture {
                        // 在子控件处理前观察触摸，不消费事件，保留按钮点击和列表滚动
                        val down = awaitFirstDown(
                            requireUnconsumed = false,
                            pass = PointerEventPass.Initial
                        )
                        val field = owner.focusedField ?: return@awaitEachGesture
                        val up = awaitTapUp(down) ?: return@awaitEachGesture
                        val coordinates = host.coordinates ?: return@awaitEachGesture

                        // 只清除按下时的焦点，避免打断用户切换输入框
                        if (owner.focusedField !== field) return@awaitEachGesture
                        if (field.isOutside(coordinates, down.position, up)) {
                            focusManager.clearFocus()
                        }
                    }
                },
            propagateMinConstraints = true
        ) {
            content()
        }
    }
}

// 跟踪最先按下的手指，移动超过触摸阈值或达到长按时限就取消本次点击判定
private suspend fun AwaitPointerEventScope.awaitTapUp(down: PointerInputChange): Offset? {
    val touchSlop = viewConfiguration.touchSlop
    val timeout = viewConfiguration.longPressTimeoutMillis

    while (true) {
        val change = awaitPointerEvent(PointerEventPass.Initial)
            .changes.firstOrNull { it.id == down.id } ?: return null
        if ((change.position - down.position).getDistance() > touchSlop) return null
        if (change.uptimeMillis - down.uptimeMillis >= timeout) return null
        if (!change.pressed) return change.position
    }
}

/**
 * 将 Compose 输入框接入 InputFocusDismissal，修饰范围应包含图标等装饰区域
 */
@Composable
fun Modifier.inputFocusDismissal(): Modifier {
    val owner = LocalInputFocusOwner.current ?: return this
    val field = remember { InputFocusTarget() }
    return this
        .onGloballyPositioned { field.coordinates = it }
        .onFocusChanged { owner.updateFocus(field, it.isFocused) }
}

/**
 * 从 nativeEditor 监听焦点变化，用外层 Compose 装饰框的边界判断点击位置
 */
@Composable
fun Modifier.inputFocusDismissal(nativeEditor: View?): Modifier {
    val owner = LocalInputFocusOwner.current
    val field = remember { InputFocusTarget() }
    if (owner == null || nativeEditor == null) return this
    DisposableEffect(nativeEditor) {
        // 先转发给原监听器，保留输入会话和软键盘处理，退出组合时恢复原监听器
        val previousListener = nativeEditor.onFocusChangeListener
        val listener = View.OnFocusChangeListener { view, hasFocus ->
            previousListener?.onFocusChange(view, hasFocus)
            owner.updateFocus(field, hasFocus)
        }
        nativeEditor.onFocusChangeListener = listener
        onDispose {
            nativeEditor.onFocusChangeListener = previousListener
            owner.updateFocus(field, false)
        }
    }
    return this.onGloballyPositioned { field.coordinates = it }
}

@Preview(showBackground = true)
@Composable
private fun InputFocusDismissalPreview() {
    ToolSystemPdaProjectTheme {
        InputFocusDismissal {
            OutlinedInputField(value = "扳手", onValueChange = {}, placeholder = "搜索工器具")
        }
    }
}
