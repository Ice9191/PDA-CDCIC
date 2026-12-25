package com.hxb.myandroidapp_1021.feedback.business.otherpicking

import com.hxb.myandroidapp_1021.feedback.error.ServiceError

enum class OtherPickingServiceError(
    override val code: String,
    override val reason: String,
    override val userMessage: String
) : ServiceError {
    INVALID_LINES(
        "OTHERPICKING-SER-001",
        "拣选明细为空或可提交明细数量与所选行号数量不一致",
        "拣选明细无效，请重新核对"
    )
}
