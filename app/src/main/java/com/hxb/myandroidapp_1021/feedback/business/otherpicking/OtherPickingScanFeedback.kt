package com.hxb.myandroidapp_1021.feedback.business.otherpicking

import com.hxb.myandroidapp_1021.feedback.shared.PickingMessage
import com.hxb.myandroidapp_1021.feedback.shared.ScanMessage

/**
 * 其他扫描拣选页面普通反馈，异常来源见 OtherPickingApiError、OtherPickingServiceError 和 NetworkError
 * 人工拣选页空态由 ManualPickingList 经 ScanMessage 间接展示
 */
object OtherPickingScanFeedback {
    const val LOAD_FAILED = "拣选明细加载失败，请重试"
    const val CONFIRM_BATCH = PickingMessage.CONFIRM_BATCH
    const val SUBMIT_FAILED = "拣选提交失败，请重试"

    fun batchSummary(count: Int): String = PickingMessage.batchSummary(count = count)

    fun emptyReadTools(actionLabel: String): String =
        ScanMessage.emptyReadTools(actionLabel = actionLabel)

    fun emptyUnreadTools(actionLabel: String): String =
        ScanMessage.emptyUnreadTools(actionLabel = actionLabel)
}
