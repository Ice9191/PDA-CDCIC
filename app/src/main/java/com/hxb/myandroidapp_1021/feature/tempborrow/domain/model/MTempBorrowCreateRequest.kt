package com.hxb.myandroidapp_1021.feature.tempborrow.domain.model

data class MTempBorrowCreateRequest(
    val workOrderNo: String, // 工单号
    val borrower: String,    // 借用人
    val workshop: String,    // 车间
    val workGroup: String,   // 工班
    val remark: String,      // 备注
    val rfids: List<String>  // 器具编码列表
)
