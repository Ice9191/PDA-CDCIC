package com.hxb.myandroidapp_1021.feedback.business.putaway

import com.hxb.myandroidapp_1021.feedback.error.ServiceError

enum class PutawayServiceError(
    override val code: String,
    override val reason: String,
    override val userMessage: String
) : ServiceError {
    EMPTY_BATCH(
        "PUTAWAY-SER-001",
        "当前没有可提交的已扫描上架明细",
        "请先扫描待上架物资的 RFID"
    ),
    INVALID_DETAIL(
        "PUTAWAY-SER-002",
        "上架单号不一致、行号或 RFID 为空",
        "上架明细与当前单据不符，请重新进入单据"
    ),
    DUPLICATE_LINE_NO(
        "PUTAWAY-SER-003",
        "当前上架批次行号重复",
        "上架行号重复，请重新进入单据"
    )
}
