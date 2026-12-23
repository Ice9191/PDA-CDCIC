package com.hxb.myandroidapp_1021.feature.tempborrow.domain.model

data class MTempBorrowConfirmRequest(
    val orderNo: String, // 业务单号
    val lineNo: Int,     // 行号
    val rfid: String     // RFID编码
)
