package com.hxb.myandroidapp_1021.feedback.business.otherputaway

import com.hxb.myandroidapp_1021.feedback.shared.PutawayMessage
import com.hxb.myandroidapp_1021.feedback.shared.ScanMessage

object OtherPutawayScanFeedback {
    const val LOAD_FAILED = "上架明细加载失败，请重试"
    const val RFID_CHECK_REQUIRED = PutawayMessage.RFID_CHECK_REQUIRED
    const val LOCATION_REQUIRED = "请扫描或输入实际货位码"
    const val CONFIRM_PUTAWAY = PutawayMessage.CONFIRM_PUTAWAY
    const val SUCCESS = PutawayMessage.SUCCESS
    const val SUBMIT_FAILED = "上架失败，请重试"
    const val LOCATION_NOT_READ = ScanMessage.LOCATION_NOT_READ
    const val LOCATION_SCAN_FAILED = "货位码扫描失败"

    fun batchSuccess(count: Int): String = PutawayMessage.batchSuccess(count = count)

    fun batchPutawayConfirm(count: Int): String = "将已读取的 $count 件工器具上架至以下货位"

    fun emptyReadTools(actionLabel: String): String =
        ScanMessage.emptyReadTools(actionLabel = actionLabel)

    fun emptyUnreadTools(actionLabel: String): String =
        ScanMessage.emptyUnreadTools(actionLabel = actionLabel)
}
