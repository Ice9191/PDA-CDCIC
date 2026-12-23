package com.hxb.myandroidapp_1021.feature.returns.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRReturnLine(
    val lineNo: Int, // 行号
    val rfid: String // RFID编码
)
