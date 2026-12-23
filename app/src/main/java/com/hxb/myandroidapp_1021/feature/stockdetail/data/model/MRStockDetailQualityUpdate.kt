package com.hxb.myandroidapp_1021.feature.stockdetail.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRStockDetailQualityUpdate(
    val rfidCode: String,     // RFID编码
    val qualityStatus: String // 好坏件状态
)
