package com.hxb.myandroidapp_1021.feature.otherpicking.domain.model

data class MOtherPickingConfirmRequest(
    val orderNo: String,    // 业务单号
    val rfids: List<String> // 器具编码列表
)
