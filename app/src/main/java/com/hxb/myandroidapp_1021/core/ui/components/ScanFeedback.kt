package com.hxb.myandroidapp_1021.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.launch

class ScanFeedback internal constructor() {
    internal val highlights = mutableStateMapOf<Int, State<Float>>()
    internal val pulse = Animatable(0f)
}

/**
 * 以开始扫描时的已读行作为基线。每批新增行独立淡出，停止扫描时取消所有动画。
 */
@Composable
fun rememberScanFeedback(isScanning: Boolean, readLines: List<Int>): ScanFeedback? {
    if (!isScanning) return null
    val latestLines by rememberUpdatedState(readLines)
    val feedback = remember { ScanFeedback() }
    LaunchedEffect(Unit) {
        var previous = readLines.toSet()
        snapshotFlow { latestLines }.collect { lines ->
            val current = lines.toSet()
            val added = current - previous
            previous = current
            if (added.isEmpty()) return@collect

            this@LaunchedEffect.launch {
                val fade = Animatable(1f)
                added.forEach { feedback.highlights[it] = fade.asState() }
                fade.animateTo(0f, tween(300))
                added.forEach { feedback.highlights.remove(it) }
            }
            this@LaunchedEffect.launch {
                feedback.pulse.snapTo(1f)
                feedback.pulse.animateTo(0f, tween(300))
            }
        }
    }
    return feedback
}
