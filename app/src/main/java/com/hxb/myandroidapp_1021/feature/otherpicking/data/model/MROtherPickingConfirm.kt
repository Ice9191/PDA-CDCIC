package com.hxb.myandroidapp_1021.feature.otherpicking.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MROtherPickingConfirm(
    val orderNo: String,    // 业务单号
    val rfids: List<String> // 器具编码列表
)
