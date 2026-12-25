package com.hxb.myandroidapp_1021.feedback.business.tempborrow

import com.hxb.myandroidapp_1021.feedback.shared.ListMessage

/**
 * 确认借出页面普通反馈，异常来源见 TempBorrowApiError 和 NetworkError
 */
object TempBorrowConfirmFeedback {
    const val EMPTY_TOOL_DETAIL = ListMessage.EMPTY_TOOL_DETAIL
    const val LOAD_FAILED = "临时借出单加载失败"
    const val CONFIRMED = "已确认借出"
    const val CONFIRMED_WITH_RETURN_ORDER = "已确认借出，已自动生成临时归还单"
    const val SUBMIT_FAILED = "确认借出失败，请重试"
}
