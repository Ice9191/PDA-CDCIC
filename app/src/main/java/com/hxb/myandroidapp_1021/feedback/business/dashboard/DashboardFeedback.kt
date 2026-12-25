package com.hxb.myandroidapp_1021.feedback.business.dashboard

/**
 * 工作台页面普通反馈，异常来源见 DashboardApiError 和 NetworkError
 */
object DashboardFeedback {
    const val LOAD_FAILED = "工作台加载失败，请重试"
    const val LOGOUT_FAILED = "退出失败，无法清除本地登录会话"
}
