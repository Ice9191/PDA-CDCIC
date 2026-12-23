package com.hxb.myandroidapp_1021.feature.returns.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRReturnConfirm(
    val orderNo: String,          // 业务单号
    val locationCode: String,     // 实际货位码
    val items: List<MRReturnLine> // 本批明细
)
