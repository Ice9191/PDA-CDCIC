package com.hxb.myandroidapp_1021.feedback.shared

object ScanMessage {
    const val LOCATION_NOT_READ = "未读到货位码"

    fun emptyReadTools(actionLabel: String): String = "暂无已${actionLabel}工具"

    fun emptyUnreadTools(actionLabel: String): String = "暂无未${actionLabel}工具"
}
