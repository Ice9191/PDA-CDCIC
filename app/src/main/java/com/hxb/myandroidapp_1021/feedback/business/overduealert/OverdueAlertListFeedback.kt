package com.hxb.myandroidapp_1021.feedback.business.overduealert

import com.hxb.myandroidapp_1021.feedback.shared.ListMessage
import com.hxb.myandroidapp_1021.feedback.shared.ValidationMessage

/**
 * 超期告警列表页面普通反馈，异常来源见 OverdueAlertApiError 和 NetworkError
 */
object OverdueAlertListFeedback {
    const val EMPTY_OVERDUE_ALERT = "暂无超期告警"
    const val LOAD_MORE_FAILED = ListMessage.LOAD_MORE_FAILED
    const val NO_MORE_DATA = ListMessage.NO_MORE_DATA
    const val INVALID_DATE_FORMAT = ValidationMessage.INVALID_DATE_FORMAT
    const val INVALID_DATE_RANGE = ValidationMessage.INVALID_DATE_RANGE
}
