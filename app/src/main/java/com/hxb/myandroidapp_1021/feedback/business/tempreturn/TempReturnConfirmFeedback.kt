package com.hxb.myandroidapp_1021.feedback.business.tempreturn

import com.hxb.myandroidapp_1021.feedback.shared.ListMessage

/**
 * 确认归还页面普通反馈，异常来源见 TempReturnApiError 和 NetworkError
 */
object TempReturnConfirmFeedback {
    const val EMPTY_TOOL_DETAIL = ListMessage.EMPTY_TOOL_DETAIL
    const val LOAD_FAILED = "临时归还单加载失败"
    const val RETURNER_REQUIRED = "请填写归还人"
    const val RETURN_LOCATION_REQUIRED = "请填写归还库位"
    const val REGISTER_INFO_REQUIRED = "请先登记归还信息"
    const val CONFIRMED_PENDING_PUTAWAY = "已确认归还，器具待上架"
    const val SUBMIT_FAILED = "确认归还失败，请重试"
}
