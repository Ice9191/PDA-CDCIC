package com.hxb.myandroidapp_1021.feedback.business.picking

import com.hxb.myandroidapp_1021.feedback.shared.ListMessage
import com.hxb.myandroidapp_1021.feedback.shared.ValidationMessage

/**
 * 拣选单列表页面普通反馈，异常来源见 PickingApiError 和 NetworkError
 * 当前列表空态文案为空字符串，暂不补充默认文案
 */
object PickingListFeedback {
    const val LOAD_MORE_FAILED = ListMessage.LOAD_MORE_FAILED
    const val NO_MORE_DATA = ListMessage.NO_MORE_DATA
    const val INVALID_DATE_FORMAT = ValidationMessage.INVALID_DATE_FORMAT
    const val INVALID_DATE_RANGE = ValidationMessage.INVALID_DATE_RANGE
    const val PICKING_SUCCESS = "拣选成功"
    const val CLOSE_ORDER_FAILED = "关闭拣选单失败，请重试"
    const val WORK_GROUP_LOAD_FAILED = "工班查询失败，请重试"

    fun closeOrderConfirm(remaining: Int): String =
        "剩余${remaining}条未拣选明细将无法继续拣选，是否确认关闭？"
}
