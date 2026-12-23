package com.hxb.myandroidapp_1021.feature.otherpicking.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MROtherPickingRfid(
    val epc: String // 标签原始编码
)
