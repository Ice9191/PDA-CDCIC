package com.hxb.myandroidapp_1021.feedback.shared

object ScanMessage {
    const val LOCATION_NOT_READ = "未读到货位码"
    const val MANUAL_CONFIRM_TITLE = "确认操作"

    fun emptyReadTools(actionLabel: String): String = "暂无已${actionLabel}工具"

    fun emptyUnreadTools(actionLabel: String): String = "暂无未${actionLabel}工具"

    fun manualReadCount(count: Int): String = "人工读取 $count 件工具"

    fun cancelReadCount(count: Int): String = "取消读取 $count 件工具"
}
