package com.hxb.myandroidapp_1021.feature.tempborrow.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRTempBorrowConfirm(
    val orderNo: String, // 业务单号
    val lineNo: Int,     // 行号
    val rfid: String     // RFID编码
)
