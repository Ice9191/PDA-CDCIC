package com.hxb.myandroidapp_1021.feature.putaway.domain.model

import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayOrderStatus

data class MPutawayOrder(
    val inboundOrderNo: String,      // 入库单号
    val orderNo: String,             // 上架单号
    val status: EPutawayOrderStatus, // 上架状态
    val operator: String,            // 上架人
    val putawayTime: String,         // 上架时间
    val warehouse: String,           // 仓库
    val completedCount: Int,         // 已上架数量
    val totalCount: Int              // 明细总数
) {
    // 待上架数量
    val pendingCount: Int get() = (totalCount - completedCount).coerceAtLeast(0)
}
