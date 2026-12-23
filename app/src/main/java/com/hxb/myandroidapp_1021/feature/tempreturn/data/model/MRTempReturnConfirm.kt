package com.hxb.myandroidapp_1021.feature.tempreturn.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRTempReturnConfirm(
    val orderNo: String,        // 业务单号
    val lineNo: Int,            // 行号
    val rfid: String,           // RFID编码
    val returner: String,       // 归还人
    val workOrderNo: String,    // 工单号
    val returnLocation: String, // 归还库位
    val remark: String          // 备注
)
