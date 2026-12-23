package com.hxb.myandroidapp_1021.feature.tempborrow.domain.model

import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowDetailStatus
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowStatus

data class MTempBorrowOrder(
    val orderNo: String,                 // 业务单号
    val status: ETempBorrowStatus,       // 状态
    val workOrderNo: String,             // 工单号
    val borrower: String,                // 借用人
    val workshop: String,                // 车间
    val workGroup: String,               // 工班
    val borrowTime: String,              // 借出时间
    val remark: String,                  // 备注
    val createdBy: String,               // 创建人
    val createdAt: String,               // 创建时间
    val updatedBy: String,               // 更新人
    val updatedAt: String,               // 更新时间
    val details: List<MTempBorrowDetail> // 单据明细
) {
    // 明细总数
    val totalCount: Int get() = details.size
    // 已借出数量
    val borrowedCount: Int get() = details.count { it.status == ETempBorrowDetailStatus.BORROWED }
    // 待处理数量
    val pendingCount: Int get() = totalCount - borrowedCount
}
