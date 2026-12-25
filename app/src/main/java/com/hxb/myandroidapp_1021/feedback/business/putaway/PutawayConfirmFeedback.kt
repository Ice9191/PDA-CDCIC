package com.hxb.myandroidapp_1021.feedback.business.putaway

import com.hxb.myandroidapp_1021.feedback.shared.ScanMessage

object PutawayConfirmFeedback {
    const val EMPTY_DETAIL = "暂无匹配明细"
    const val LOAD_FAILED = "上架明细加载失败，请重试"
    const val LOCATION_NOT_READ = ScanMessage.LOCATION_NOT_READ
    const val LOCATION_SCAN_FAILED = "货位码扫描失败"
    const val SUBMIT_FAILED = "上架失败，请重试"

    fun success(count: Int): String = "上架成功 $count 件"

    fun failureReason(lineNo: String, reason: String?): String = "行号 $lineNo：$reason"

    fun partialSuccess(successCount: Int, failedCount: Int, reasons: String): String =
        "成功 $successCount 件，失败 $failedCount 件\n$reasons"

    fun retryLocation(location: String): String = "请重扫原货位 $location"

    fun locationChanged(location: String): String =
        "${retryLocation(location = location)}，更换货位前请重新进入单据核对明细"
}
