package com.hxb.myandroidapp_1021.core.ui.components.background

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 极简工业图纸风登录页背景：浅灰工程方格底纹与下方实色斜切分区
 */
@Composable
fun LoginBackground(modifier: Modifier = Modifier) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val planeColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    val accentLineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val gridStep = 32.dp.toPx()
        val strokeThin = 0.6.dp.toPx()

        var x = gridStep
        while (x < w) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = strokeThin)
            x += gridStep
        }
        var y = gridStep
        while (y < h) {
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = strokeThin)
            y += gridStep
        }

        val leftY = h * 0.66f
        val rightY = h * 0.56f
        val planePath = Path().apply {
            moveTo(0f, leftY)
            lineTo(w, rightY)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = planePath, color = planeColor)
        drawLine(
            color = accentLineColor,
            start = Offset(0f, leftY),
            end = Offset(w, rightY),
            strokeWidth = 1.dp.toPx()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginBackgroundPreview() {
    ToolSystemPdaProjectTheme {
        LoginBackground(Modifier.fillMaxSize())
    }
}
