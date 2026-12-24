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
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 一个布局节点的最新坐标；输入框和失焦宿主共用，滚动或键盘顶起后按点击时的布局换算。
 */
private class InputFocusTarget {
    var coordinates: LayoutCoordinates? = null
}

/**
 * 单个窗口的输入框登记：只保存当前实际聚焦的输入框，换焦时只撤销属于该输入框的登记。
 */
private class InputFocusOwner {
    var focusedField: InputFocusTarget? = null
}

private val LocalInputFocusOwner = compositionLocalOf<InputFocusOwner?> { null }

/**
 * 输入框失焦容器：记录本窗口实际聚焦的输入框，点击输入框外部时清除焦点并收起软键盘。
 * Initial 阶段只观察按下与抬起、不消费事件，按钮、列表和另一个输入框的点击仍按原逻辑执行；
 * 按下后移动超过触摸阈值视为拖动滚动，按住超过长按阈值不算点击，两种手势都不做失焦处理。
 * 弹层和弹窗是独立窗口，必须分别放在各自的内容内部，内部输入框才能拿到本窗口的焦点管理器。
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
                    val touchSlop = viewConfiguration.touchSlop
                    val longPressTimeout = viewConfiguration.longPressTimeoutMillis
                    awaitEachGesture {
                        val down = awaitFirstDown(
                            requireUnconsumed = false,
                            pass = PointerEventPass.Initial
                        )
                        // 按下时先记住当前聚焦的输入框，手势中换焦后不再按这个输入框清理
                        val field = owner.focusedField
                        var moved = false
                        var upPosition: Offset? = null
                        var upTime = 0L
                        while (upPosition == null) {
                            val change = awaitPointerEvent(PointerEventPass.Initial)
                                .changes.firstOrNull { it.id == down.id } ?: break
                            if ((change.position - down.position).getDistance() > touchSlop) moved =
                                true
                            if (!change.pressed) {
                                upPosition = change.position
                                upTime = change.uptimeMillis
                            }
                        }
                        val tap = upPosition
                        if (moved || tap == null) return@awaitEachGesture
                        // 长按不是点击，直接用按下与抬起的时间差判断，不另外起计时器
                        if (upTime - down.uptimeMillis >= longPressTimeout) return@awaitEachGesture
                        // 手势期间取得新焦点（例如点击另一个输入框）时，只让新输入框接住这次点击
                        if (field == null || owner.focusedField !== field) return@awaitEachGesture
                        val hostCoordinates = host.coordinates ?: return@awaitEachGesture
                        val fieldCoordinates = field.coordinates ?: return@awaitEachGesture
                        if (!hostCoordinates.isAttached || !fieldCoordinates.isAttached) {
                            return@awaitEachGesture
                        }
                        // 按下和抬起都在输入框（含图标）外才算点击外部，框内编辑和光标移动不改动焦点
                        val bounds = fieldCoordinates.boundsInRoot()
                        val downOutside =
                            !bounds.contains(hostCoordinates.localToRoot(down.position))
                        val upOutside = !bounds.contains(hostCoordinates.localToRoot(tap))
                        // 清焦后由 Compose 结束文本编辑会话收起键盘，不再额外发隐藏请求
                        if (downOutside && upOutside) focusManager.clearFocus()
                    }
                },
            propagateMinConstraints = true
        ) {
            content()
        }
    }
}

/**
 * 把整个输入框（含图标）登记到所在窗口的失焦容器：聚焦时记录坐标，失焦时只撤销自己的登记。
 * 外层没有 [InputFocusDismissal] 时不做任何处理。
 */
@Composable
fun Modifier.inputFocusDismissal(): Modifier {
    val owner = LocalInputFocusOwner.current
    val field = remember { InputFocusTarget() }
    return if (owner == null) {
        this
    } else {
        this
            .onGloballyPositioned { field.coordinates = it }
            .onFocusChanged { state ->
                if (state.isFocused) {
                    owner.focusedField = field
                } else if (owner.focusedField === field) {
                    owner.focusedField = null
                }
            }
    }
}

/**
 * 把原生编辑框登记到所在窗口的失焦容器：聚焦时记录其装饰框坐标，失焦时只撤销自己的登记。
 * 链式保留编辑框原有焦点监听，避免破坏输入会话与软键盘处理；外层没有 [InputFocusDismissal] 时不做任何处理。
 */
@Composable
fun Modifier.inputFocusDismissal(nativeEditor: View?): Modifier {
    val owner = LocalInputFocusOwner.current
    val field = remember { InputFocusTarget() }
    if (owner == null || nativeEditor == null) return this
    DisposableEffect(nativeEditor) {
        val previousListener = nativeEditor.onFocusChangeListener
        val listener = View.OnFocusChangeListener { view, hasFocus ->
            previousListener?.onFocusChange(view, hasFocus)
            if (hasFocus) {
                owner.focusedField = field
            } else if (owner.focusedField === field) {
                owner.focusedField = null
            }
        }
        nativeEditor.onFocusChangeListener = listener
        onDispose {
            nativeEditor.onFocusChangeListener = previousListener
            if (owner.focusedField === field) {
                owner.focusedField = null
            }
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
