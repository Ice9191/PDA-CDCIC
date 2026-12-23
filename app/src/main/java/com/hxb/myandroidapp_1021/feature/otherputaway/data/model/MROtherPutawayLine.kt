package com.hxb.myandroidapp_1021.feature.otherputaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MROtherPutawayLine(
    val lineNo: Int, // 行号
    val rfid: String // RFID编码
)
