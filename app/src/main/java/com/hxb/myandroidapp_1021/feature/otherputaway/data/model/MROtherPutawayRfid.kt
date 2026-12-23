package com.hxb.myandroidapp_1021.feature.otherputaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MROtherPutawayRfid(
    val epc: String // 标签原始编码
)
