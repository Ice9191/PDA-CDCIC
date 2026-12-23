package com.hxb.myandroidapp_1021.feature.returns.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRReturnRfid(
    val epc: String // 标签原始编码
)
