package com.hxb.myandroidapp_1021.feature.tempreturn.domain.model

import com.hxb.myandroidapp_1021.feature.tempreturn.domain.enums.ETempReturnDetailStatus
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.enums.ETempReturnStatus

data class MTempReturnOrder(
    val orderNo: String,                 // 业务单号
    val borrowOrderNo: String,           // 来源借用单号
    val status: ETempReturnStatus,       // 状态
    val workOrderNo: String,             // 工单号
    val workshop: String,                // 车间
    val workGroup: String,               // 工班
    val borrower: String,                // 借用人
    val returner: String,                // 归还人
    val returnTime: String,              // 归还时间
    val returnLocation: String,          // 归还库位
    val remark: String,                  // 备注
    val createdBy: String,               // 创建人
    val createdAt: String,               // 创建时间
    val updatedBy: String,               // 更新人
    val updatedAt: String,               // 更新时间
    val details: List<MTempReturnDetail> // 单据明细
) {
    // 明细总数
    val totalCount: Int get() = details.size
    // 已归还数量
    val returnedCount: Int get() = details.count { it.status == ETempReturnDetailStatus.RETURNED }
    // 待处理数量
    val pendingCount: Int get() = totalCount - returnedCount
}
