package com.hxb.myandroidapp_1021.feature.returns.domain.model

data class MReturnConfirmRequest(
    val orderNo: String,         // 业务单号
    val locationCode: String,    // 实际货位码
    val items: List<MReturnLine> // 本批明细
)
