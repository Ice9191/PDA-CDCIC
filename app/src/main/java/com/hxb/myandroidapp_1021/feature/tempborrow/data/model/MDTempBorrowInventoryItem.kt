package com.hxb.myandroidapp_1021.feature.tempborrow.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDTempBorrowInventoryItem(
    val rfid: String,        // RFID编码
    val itemCode: String,    // 物资编码
    val description: String, // 物资描述
    val unit: String,        // 计量单位
    val location: String     // 货位
)
