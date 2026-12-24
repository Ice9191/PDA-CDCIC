package com.hxb.myandroidapp_1021.core.ui.components.input

import android.annotation.SuppressLint
import android.text.InputType
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.button.rememberThrottledClick
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 输入值、提示和错误由调用页面传入，输入变化通过 onValueChange 上报
 * 传入 onClick 时输入框作为只读点击区域，由调用页面打开选择弹窗，点击不会聚焦键盘
 * width 包含组件两侧留白，默认占满父布局可用宽度，与原布局一致
 * scanningPlaceholder 非空表示正在读取货位码：空字段的占位文案与边框短条改用主题主色，其余调用沿用原样式
 */
@Composable
fun OutlinedInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    scanningPlaceholder: String? = null,
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier,
    showSearchIcon: Boolean = true,
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    enabled: Boolean = true,
    width: Dp = Dp.Unspecified,
    horizontalPadding: Dp = 16.dp,
    showClearButton: Boolean = false,
    onClear: (() -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keepKeyboardOnFocusChange: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val themeBlue = MaterialTheme.colorScheme.primary
    val interactionSource = remember { MutableInteractionSource() }
    val isReadOnly = onClick != null
    val useNativeEditor = keepKeyboardOnFocusChange && enabled && !isReadOnly
    val canShowClearButton = showClearButton && enabled && !isReadOnly && value.isNotEmpty()
    val effectiveTrailingIcon: (@Composable () -> Unit)? = trailingIcon ?: if (canShowClearButton) {
        { ClearInputButton(onClick = onClear ?: { onValueChange("") }) }
    } else {
        null
    }

    Box(
        modifier = modifier
            .then(if (width == Dp.Unspecified) Modifier.fillMaxWidth() else Modifier.width(width))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = horizontalPadding, vertical = 8.dp)
    ) {
        val decorationBox: @Composable (@Composable () -> Unit) -> Unit = { innerTextField ->
            InputDecoration(
                enabled = enabled,
                isError = errorMessage != null,
                isScanning = scanningPlaceholder != null,
                interactionSource = interactionSource,
                showSearchIcon = showSearchIcon,
                showPlaceholder = value.isEmpty(),
                placeholder = scanningPlaceholder ?: placeholder,
                trailingIcon = effectiveTrailingIcon,
                innerTextField = innerTextField
            )
        }
        if (useNativeEditor) {
            NativeTextEditor(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                inputType = if (keyboardOptions.keyboardType == KeyboardType.Number) {
                    InputType.TYPE_CLASS_NUMBER
                } else {
                    InputType.TYPE_CLASS_TEXT
                },
                forceAscii = keyboardOptions.keyboardType == KeyboardType.Ascii,
                interactionSource = interactionSource,
                decorationBox = decorationBox
            )
        } else {
            BasicTextField(
                enabled = enabled,
                readOnly = isReadOnly,
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .inputFocusDismissal()
                    .semantics { if (errorMessage != null) error(errorMessage) },
                textStyle = LocalTextStyle.current.copy(color = MaterialTheme.colorScheme.onSurface),
                singleLine = true,
                keyboardOptions = keyboardOptions,
                interactionSource = interactionSource,
                cursorBrush = SolidColor(themeBlue),
                decorationBox = decorationBox
            )
        }
        if (onClick != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(role = Role.Button, onClick = onClick)
            )
        }
    }
}

@Composable
private fun InputDecoration(
    enabled: Boolean,
    isError: Boolean,
    isScanning: Boolean,
    interactionSource: MutableInteractionSource,
    showSearchIcon: Boolean,
    showPlaceholder: Boolean,
    placeholder: String,
    trailingIcon: (@Composable () -> Unit)?,
    innerTextField: @Composable () -> Unit
) {
    val themeBlue = MaterialTheme.colorScheme.primary
    val searchShape = RoundedCornerShape(4.dp)
    val searchColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.background,
        unfocusedContainerColor = MaterialTheme.colorScheme.background,
        focusedBorderColor = themeBlue,
        unfocusedBorderColor = Color.Transparent
    )
    Box {
        OutlinedTextFieldDefaults.Container(
            enabled = enabled,
            isError = isError,
            interactionSource = interactionSource,
            modifier = Modifier.matchParentSize(),
            colors = searchColors,
            shape = searchShape
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showSearchIcon) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (showPlaceholder) {
                    Text(
                        text = placeholder,
                        fontSize = 14.sp,
                        color = if (isScanning) {
                            themeBlue
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                innerTextField()
            }
            trailingIcon?.invoke()
        }
        if (isScanning) ScanningBorder(themeBlue)
    }
}

@Composable
private fun ClearInputButton(
    onClick: () -> Unit
) {
    val throttledClick = rememberThrottledClick(onClick)
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(role = Role.Button, onClick = throttledClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Clear,
            contentDescription = "Clear input",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

/**
 * 扫描中的蓝色短条：沿输入框真实边框内侧的 4.dp 圆角矩形循环移动，跨过首尾时拆成两段绘制
 * 只在绘制阶段按进度描边，不改变控件尺寸、不接管点击；进度在 draw 阶段读取，不随每帧重组页面
 */
@Composable
private fun BoxScope.ScanningBorder(
    color: Color
) {
    val transition = rememberInfiniteTransition(label = "locationScanBorder")
    val progress = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "locationScanBorderProgress"
    )
    Box(
        modifier = Modifier
            .matchParentSize()
            .drawWithCache {
                // 2.dp 短条居中压在边框上，外沿与输入框边缘对齐
                val strokeWidth = 2.dp.toPx()
                val inset = strokeWidth / 2f
                val border = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(inset, inset, size.width - inset, size.height - inset),
                            cornerRadius = CornerRadius(4.dp.toPx() - inset)
                        )
                    )
                }
                val measure = PathMeasure().apply { setPath(border, false) }
                val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                val head = Path()
                val tail = Path()
                onDrawBehind {
                    val perimeter = measure.length
                    if (perimeter <= 0f) return@onDrawBehind
                    val start = (progress.value % 1f) * perimeter
                    val end = start + perimeter * 0.15f
                    head.reset()
                    tail.reset()
                    if (end <= perimeter) {
                        measure.getSegment(start, end, head, true)
                        drawPath(head, color, style = stroke)
                    } else {
                        measure.getSegment(start, perimeter, head, true)
                        measure.getSegment(0f, end - perimeter, tail, true)
                        drawPath(head, color, style = stroke)
                        drawPath(tail, color, style = stroke)
                    }
                }
            }
    )
}

@Preview(showBackground = true)
@Composable
private fun OutlinedInputFieldPreview() {
    ToolSystemPdaProjectTheme {
        OutlinedInputField(
            value = "扳手",
            onValueChange = {},
            placeholder = "搜索工器具",
            showClearButton = true
        )
    }
}
