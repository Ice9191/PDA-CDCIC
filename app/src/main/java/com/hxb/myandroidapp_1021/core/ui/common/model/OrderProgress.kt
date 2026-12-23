package com.hxb.myandroidapp_1021.core.ui.common.model

data class OrderProgress(
    val label: String,    // 进度名称
    val completed: Int,   // 已完成数量
    val total: Int        // 总数量
) {
    // 完成比例限制在进度条支持的范围内
    val fraction: Float
        get() {
            if (total <= 0) return 0f
            return (completed.toFloat() / total).coerceIn(0f, 1f)
        }
}
