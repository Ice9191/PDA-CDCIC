package com.hxb.myandroidapp_1021.feedback.business.otherputaway

import com.hxb.myandroidapp_1021.feedback.error.ServiceError

enum class OtherPutawayServiceError(
    override val code: String,
    override val reason: String,
    override val userMessage: String
) : ServiceError {
    INVALID_LINES(
        "OTHERPUTAWAY-SER-001",
        "上架明细为空或可提交明细数量与所选行号数量不一致",
        "上架明细无效，请重新核对"
    )
}
