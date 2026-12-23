package com.hxb.myandroidapp_1021.feature.tempborrow.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDTempBorrowOrder(
    val orderNo: String,                  // 业务单号
    val status: String,                   // 状态
    val workOrderNo: String,              // 工单号
    val borrower: String,                 // 借用人
    val workshop: String,                 // 车间
    val workGroup: String,                // 工班
    val borrowTime: String,               // 借出时间
    val remark: String,                   // 备注
    val createdBy: String,                // 创建人
    val createdAt: String,                // 创建时间
    val updatedBy: String,                // 更新人
    val updatedAt: String,                // 更新时间
    val details: List<MDTempBorrowDetail> // 单据明细
)
