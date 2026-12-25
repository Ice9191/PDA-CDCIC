package com.hxb.myandroidapp_1021.feedback.business.tempborrow

import com.hxb.myandroidapp_1021.feedback.shared.ListMessage

/**
 * 临时借用列表与新建页面普通反馈，异常来源见 TempBorrowApiError 和 NetworkError
 */
object TempBorrowListFeedback {
    const val EMPTY_ORDER = ListMessage.EMPTY_ORDER
    const val EMPTY_SELECTED_TOOLS = "暂无已添加的工器具"
    const val LOAD_MORE_FAILED = ListMessage.LOAD_MORE_FAILED
    const val NO_MORE_DATA = ListMessage.NO_MORE_DATA
    const val BORROWER_REQUIRED = "请填写借用人"
    const val TOOL_REQUIRED = "请至少添加一件器具"
    const val OPTIONS_LOAD_FAILED = "选项加载失败，请重试"
    const val SAVE_FAILED = "保存借出单失败，请重试"
}
