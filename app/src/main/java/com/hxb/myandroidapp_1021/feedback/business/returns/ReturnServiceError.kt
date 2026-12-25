package com.hxb.myandroidapp_1021.feedback.business.returns

import com.hxb.myandroidapp_1021.feedback.error.ServiceError

enum class ReturnServiceError(
    override val code: String,
    override val reason: String,
    override val userMessage: String
) : ServiceError {
    INVALID_LINES(
        "RETURNS-SER-001",
        "归还上架明细为空或可提交明细数量与所选行号数量不一致",
        "上架明细无效，请重新核对"
    )
}
