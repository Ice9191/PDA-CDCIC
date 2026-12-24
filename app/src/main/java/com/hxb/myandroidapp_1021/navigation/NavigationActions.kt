package com.hxb.myandroidapp_1021.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.withResumed
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import kotlinx.coroutines.launch

const val SUBMITTED = "submitted"
const val PICKING_SUBMITTED = "pickingSubmitted"
const val PUTAWAY_SUBMITTED = "putawaySubmitted"

private fun NavController.runFrom(entry: NavBackStackEntry, action: () -> Unit) {
    if (currentBackStackEntry === entry && entry.lifecycle.currentState == Lifecycle.State.RESUMED) {
        action()
    }
}

@Composable
fun NavController.onCompletionFrom(
    entry: NavBackStackEntry,
    action: () -> Unit
): () -> Unit {
    val scope = rememberCoroutineScope()
    return {
        // 保存或提交可能在应用切到后台时完成，等来源页恢复后再处理返回。
        scope.launch {
            entry.lifecycle.withResumed { runFrom(entry, action) }
        }
    }
}

fun NavController.navigateFrom(entry: NavBackStackEntry, route: Any) {
    runFrom(entry) {
        navigate(route) { launchSingleTop = true }
    }
}

fun NavController.safeBack(entry: NavBackStackEntry): () -> Unit = {
    runFrom(entry) {
        if (previousBackStackEntry != null) popBackStack()
    }
}

fun NavController.backToDashboard(entry: NavBackStackEntry): () -> Unit = {
    runFrom(entry) { popBackStack<Dashboard>(false) }
}

fun NavController.openScanConfig(entry: NavBackStackEntry): () -> Unit = {
    navigateFrom(entry, ScanConfig)
}

@Composable
fun NavBackStackEntry.OnSubmitted(key: String, onSubmitted: () -> Unit) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (savedStateHandle.remove<Boolean>(key) == true) onSubmitted()
    }
}
