package com.hxb.myandroidapp_1021.feature.otherpicking.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDOtherPickingDetail(
    val lineNo: Int,         // 行号
    val rfid: String,        // RFID编码
    val itemCode: String,    // 物资编码
    val description: String, // 物资描述
    val unit: String,        // 计量单位
    val batchNo: String,     // 批次号
    val warehouse: String,   // 仓库
    val location: String,    // 货位
    val status: String       // 状态
)
