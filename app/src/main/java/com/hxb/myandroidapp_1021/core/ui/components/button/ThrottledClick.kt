package com.hxb.myandroidapp_1021.core.ui.components.button

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

private const val CLICK_THROTTLE_MS = 300L

/**
 * 为单个按钮生成独立的时间窗口点击回调：首次点击立即执行，窗口内的后续点击忽略且不重置窗口，到期恢复。
 * 计时用返回 lambda 捕获的普通可变值保存，不触发重组；业务回调经 rememberUpdatedState 始终保持最新。
 */
@Composable
fun rememberThrottledClick(onClick: () -> Unit): () -> Unit {
    val latestClick = rememberUpdatedState(onClick)
    return remember {
        // 初值取负窗口，保证系统刚启动、时间值很小时首次点击也能通过判断。
        var lastAcceptedAt = -CLICK_THROTTLE_MS
        {
            val now = SystemClock.elapsedRealtime()
            if (now - lastAcceptedAt >= CLICK_THROTTLE_MS) {
                lastAcceptedAt = now
                latestClick.value()
            }
        }
    }
}
