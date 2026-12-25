package com.hxb.myandroidapp_1021.feedback.business.stockdetail

import com.hxb.myandroidapp_1021.feedback.shared.ListMessage
import com.hxb.myandroidapp_1021.feedback.shared.ValidationMessage

/**
 * 库存明细列表页面普通反馈，异常来源见 StockDetailApiError 和 NetworkError
 */
object StockDetailListFeedback {
    const val EMPTY_STOCK_DETAIL = "暂无库存明细"
    const val LOAD_MORE_FAILED = ListMessage.LOAD_MORE_FAILED
    const val NO_MORE_DATA = ListMessage.NO_MORE_DATA
    const val INVALID_DATE_FORMAT = ValidationMessage.INVALID_DATE_FORMAT
    const val INVALID_DATE_RANGE = ValidationMessage.INVALID_DATE_RANGE
    const val QUALITY_UPDATE_SUCCESS = "好坏件变更成功"
    const val QUALITY_UPDATE_FAILED = "好坏件变更失败，请重试"
}
