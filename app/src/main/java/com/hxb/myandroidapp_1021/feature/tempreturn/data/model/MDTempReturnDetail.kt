package com.hxb.myandroidapp_1021.feature.tempreturn.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDTempReturnDetail(
    val orderNo: String,     // 业务单号
    val lineNo: Int,         // 行号
    val status: String,      // 状态
    val rfid: String,        // RFID编码
    val itemCode: String,    // 物资编码
    val description: String, // 物资描述
    val unit: String,        // 计量单位
    val createdBy: String,   // 创建人
    val createdAt: String,   // 创建时间
    val updatedBy: String,   // 更新人
    val updatedAt: String    // 更新时间
)
