package com.hxb.myandroidapp_1021.core.ui.components.bar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import kotlin.math.abs

@Composable
fun PutawayScanHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    readingRfid: Boolean,
    readingLocation: Boolean
) {
    val active = readingRfid || readingLocation
    val accent = AppColors.Primary
    val phase = if (active) {
        rememberInfiniteTransition(label = "scan").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                tween(
                    if (readingLocation) 900 else 1200,
                    easing = LinearEasing
                )
            ),
            label = "scanPhase"
        )
    } else null

    Column(Modifier.background(MaterialTheme.colorScheme.surface)) {
        OutlinedInputField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = "单号 / 物资 RFID / 仓库",
            trailingIcon = {
                val mode = when {
                    readingLocation -> ScanIconMode.LOCATION
                    readingRfid -> ScanIconMode.RFID
                    else -> ScanIconMode.IDLE
                }
                ScanIcon(mode, accent)
            }
        )
        HorizontalDivider()
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScanStep("1", "扫工器具 RFID", readingRfid, accent)
            HorizontalDivider(Modifier.weight(1f))
            ScanStep("2", "扫库位码上架", readingLocation, accent)
        }
        val track =
            if (active) accent.copy(alpha = 0.15f) else MaterialTheme.colorScheme.outlineVariant
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .background(track)
        ) {
            val t = phase?.value ?: return@Canvas
            val fraction =
                if (readingLocation) 0.2f else 0.18f + 0.82f * (t / 0.7f).coerceAtMost(1f)
            val position = if (readingLocation) 1f - abs(2 * t - 1f) else 0.5f
            drawRect(
                color = accent,
                topLeft = Offset(size.width * (1 - fraction) * position, 0f),
                size = Size(size.width * fraction, size.height),
                alpha = if (readingLocation) 1f else 1f - t
            )
        }
    }
}

@Composable
private fun ScanStep(number: String, label: String, active: Boolean, accent: Color) {
    val color = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .size(18.dp)
                .background(if (active) AppColors.PrimaryContainer else AppColors.UnreadBackground),
            contentAlignment = Alignment.Center
        ) {
            Text(number, fontSize = 11.sp, lineHeight = 14.sp, color = color)
        }
        Text(
            label,
            fontSize = 13.sp,
            color = color,
            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal
        )
    }
}

private enum class ScanIconMode(val description: String) {
    IDLE("Scanner"),
    RFID("Scanning RFID"),
    LOCATION("Scanning location")
}

@Composable
private fun ScanIcon(mode: ScanIconMode, accent: Color) {
    val idle = Color(0xFF666666)
    val easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val frameColor = animateColorAsState(
        if (mode == ScanIconMode.IDLE) idle else accent,
        tween(200, easing = easing),
        label = "frameColor"
    )
    val frame = remember {
        PathParser().parsePathString(
            "M4 8V5a1 1 0 0 1 1-1h3M16 4h3a1 1 0 0 1 1 1v3" +
                    "M20 16v3a1 1 0 0 1-1 1h-3M8 20H5a1 1 0 0 1-1-1v-3"
        ).toPath()
    }
    val qr = remember {
        PathParser().parsePathString("M8 8h3v3H8zM13 8h3v3h-3zM8 13h3v3H8zM13 13h3v3h-1.5").toPath()
    }
    // 四角框固定在同一位置，仅切换框内图案
    AnimatedContent(
        targetState = mode,
        modifier = Modifier
            .size(24.dp)
            .semantics { contentDescription = mode.description }
            .drawBehind {
                scale(size.width / 24f, pivot = Offset.Zero) {
                    drawPath(frame, frameColor.value, style = Stroke(1.8f, cap = StrokeCap.Round))
                }
            },
        transitionSpec = {
            val enter = fadeIn(tween(180, easing = easing)) +
                    scaleIn(tween(200, easing = easing), initialScale = 0.78f)
            val exit = fadeOut(tween(180, easing = easing)) +
                    scaleOut(tween(200, easing = easing), targetScale = 0.78f)
            enter togetherWith exit
        },
        label = "scanIcon"
    ) { state ->
        when (state) {
            ScanIconMode.IDLE -> Canvas(Modifier.size(24.dp)) {
                scale(size.width / 24f, pivot = Offset.Zero) {
                    drawPath(
                        qr,
                        idle,
                        style = Stroke(1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            ScanIconMode.RFID -> RfidWaves(accent)
            ScanIconMode.LOCATION -> LocationLaser(accent)
        }
    }
}

@Composable
private fun RfidWaves(color: Color) {
    val animation = rememberInfiniteTransition(label = "rfid")
    val easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
    val breath = animation.animateFloat(
        0f, 1f, infiniteRepeatable(tween(550, easing = easing), RepeatMode.Reverse), label = "dot"
    )
    val inner = animation.animateFloat(
        0.25f, 0.25f, infiniteRepeatable(keyframes {
            durationMillis = 1150
            0.25f at 0 using easing
            1f at 288
            1f at 633 using easing
        }), label = "innerWave"
    )
    val outer = animation.animateFloat(
        0.18f, 0.18f, infiniteRepeatable(keyframes {
            durationMillis = 1150
            0.18f at 230 using easing
            1f at 575
            1f at 863 using easing
        }), label = "outerWave"
    )
    Canvas(Modifier.size(24.dp)) {
        val unit = size.width / 24f
        drawCircle(
            color,
            1.4f * unit * (0.82f + 0.26f * breath.value),
            alpha = 0.35f + 0.65f * breath.value
        )
        repeat(2) { i ->
            val radius = (if (i == 0) 3.7f else 6.8f) * unit
            val opacity = if (i == 0) inner.value else outer.value
            repeat(2) { side ->
                drawArc(
                    color, 180f * side - 45f, 90f, false,
                    center - Offset(radius, radius), Size(radius * 2, radius * 2),
                    alpha = opacity, style = Stroke(1.6f * unit, cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
private fun LocationLaser(color: Color) {
    val sweep = rememberInfiniteTransition(label = "locationLaser").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(475, easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)),
            RepeatMode.Reverse
        ),
        label = "laserPosition"
    )
    Canvas(Modifier.size(24.dp)) {
        scale(size.width / 24f, pivot = Offset.Zero) {
            drawRect(color, Offset(7.5f, 8.2f), Size(1.2f, 7.6f), alpha = 0.32f)
            drawRect(color, Offset(10f, 8.2f), Size(1.9f, 7.6f), alpha = 0.32f)
            drawRect(color, Offset(13.2f, 8.2f), Size(1.1f, 7.6f), alpha = 0.32f)
            drawRect(color, Offset(15.4f, 8.2f), Size(1.2f, 7.6f), alpha = 0.32f)
            val y = 6.5f + 11f * sweep.value
            drawLine(
                color,
                Offset(6f, y),
                Offset(18f, y),
                1.9f,
                StrokeCap.Round,
                alpha = 0.9f + 0.1f * sweep.value
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PutawayScanHeaderPreview() {
    ToolSystemPdaProjectTheme {
        PutawayScanHeader("", {}, readingRfid = true, readingLocation = false)
    }
}
