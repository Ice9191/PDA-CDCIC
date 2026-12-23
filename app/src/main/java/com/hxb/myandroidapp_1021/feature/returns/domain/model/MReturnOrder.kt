package com.hxb.myandroidapp_1021.feature.returns.domain.model

import com.hxb.myandroidapp_1021.feature.returns.domain.enums.EReturnOrderStatus

data class MReturnOrder(
    val orderNo: String,             // 业务单号
    val returnOrderNo: String,       // 归还单号
    val workOrderNo: String,         // 工单号
    val createdBy: String,           // 创建人
    val createdAt: String,           // 创建时间
    val updatedBy: String,           // 更新人
    val updatedAt: String,           // 更新时间
    val putawayBy: String,           // 上架人
    val putawayAt: String,           // 上架时间
    val location: String,            // 货位
    val status: EReturnOrderStatus,  // 状态
    val details: List<MReturnDetail> // 单据明细
) {
    // 明细总数
    val totalCount: Int get() = details.size
    // 已上架数量
    val putawayCount: Int get() = details.count { it.isPutaway }
    // 待处理数量
    val pendingCount: Int get() = details.count { it.canPutaway }
}
