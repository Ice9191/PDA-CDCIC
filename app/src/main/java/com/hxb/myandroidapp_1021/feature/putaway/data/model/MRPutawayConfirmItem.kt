package com.hxb.myandroidapp_1021.feature.putaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRPutawayConfirmItem(
    val lineNo: String, // 上架行号
    val rfid: String    // 物资标签编码
)
