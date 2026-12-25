package com.hxb.myandroidapp_1021.feedback.business.picking

import com.hxb.myandroidapp_1021.feedback.error.ApiError

enum class PickingApiError(
    override val code: String,
    override val reason: String
) : ApiError {
    ORDER_LIST_DATA_NULL("PICKING-API-001", "拣选列表响应 data 为空"),
    ORDER_DETAIL_DATA_NULL("PICKING-API-002", "拣选详情响应 data 为空"),
    SUBMIT_DATA_NULL("PICKING-API-003", "拣选提交响应 data 为空"),
    CLOSE_ORDER_DATA_NULL("PICKING-API-004", "关闭拣选单响应 data 为空"),
    WORK_GROUP_DATA_NULL("PICKING-API-005", "工班查询响应 data 为空"),
    INVALID_ORDER_STATUS("PICKING-API-006", "无法识别拣选单状态"),
    INVALID_DETAIL_STATUS("PICKING-API-007", "无法识别拣选明细状态"),
    ORDER_NO_MISMATCH("PICKING-API-008", "返回的拣选单号与请求单号不一致")
}
