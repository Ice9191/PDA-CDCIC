package com.hxb.myandroidapp_1021.core.ui.components.button

import android.annotation.SuppressLint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.common.model.ScanControlButton
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@Composable
fun ScanControlButtons(
    isScanning: Boolean,
    onScanClick: () -> Unit,
    scanEnabled: Boolean,
    secondButton: ScanControlButton,
    thirdButton: ScanControlButton? = null,
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier
) {
    val themeBlue = MaterialTheme.colorScheme.primary
    val progress = if (isScanning) {
        rememberInfiniteTransition(label = "RFID").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
            label = "scanProgress"
        )
    } else null

    Column(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onScanClick,
                enabled = scanEnabled,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                contentPadding = PaddingValues(4.dp),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isScanning) MaterialTheme.colorScheme.error else themeBlue
                )
            ) {
                if (progress != null) {
                    ScanSignal { progress.value }
                }
                Text(
                    text = if (isScanning) "停止扫描" else "RFID 扫描",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Button(
                onClick = secondButton.onClick,
                enabled = secondButton.enabled,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                contentPadding = PaddingValues(4.dp),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeBlue)
            ) {
                Text(secondButton.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            if (thirdButton != null) {
                Button(
                    onClick = thirdButton.onClick,
                    enabled = thirdButton.enabled,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    contentPadding = PaddingValues(4.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themeBlue,
                        disabledContainerColor = AppColors.DisabledContainer
                    )
                ) {
                    Text(
                        text = thirdButton.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
        Canvas(Modifier.fillMaxWidth().height(8.dp).background(MaterialTheme.colorScheme.background)) {
            if (progress == null) return@Canvas
            val width = size.width * 0.4f
            val left = (size.width + width) * progress.value - width
            val edge = themeBlue.copy(alpha = 0f)
            drawRect(
                brush = Brush.horizontalGradient(listOf(edge, themeBlue, edge), left, left + width),
                topLeft = Offset(0f, 2.dp.toPx()),
                size = Size(size.width, 4.dp.toPx())
            )
        }
    }
}

@Composable
private fun ScanSignal(
    progress: () -> Float
) {
    Canvas(Modifier.padding(end = 3.dp).size(16.dp)) {
        val origin = Offset(2.dp.toPx(), center.y)
        val stroke = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(Color.White, 1.5.dp.toPx(), origin)
        repeat(3) { index ->
            val radius = (5 + index * 4).dp.toPx()
            val phase = progress() * 5f - index
            drawArc(
                color = Color.White,
                startAngle = -35f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = origin - Offset(radius, radius),
                size = Size(radius * 2, radius * 2),
                alpha = 0.2f + 0.8f * minOf(phase, 3f - phase).coerceIn(0f, 1f),
                style = stroke
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScanControlButtonsPreview() {
    ToolSystemPdaProjectTheme {
        ScanControlButtons(
            isScanning = false,
            onScanClick = {},
            scanEnabled = true,
            secondButton = ScanControlButton(text = "手动录入", onClick = {})
        )
    }
}
