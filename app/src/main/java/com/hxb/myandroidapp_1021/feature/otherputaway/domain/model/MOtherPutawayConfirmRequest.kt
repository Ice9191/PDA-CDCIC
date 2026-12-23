package com.hxb.myandroidapp_1021.feature.otherputaway.domain.model

data class MOtherPutawayConfirmRequest(
    val orderNo: String,               // 业务单号
    val locationCode: String,          // 实际货位码
    val items: List<MOtherPutawayLine> // 本批明细
)
