package com.hxb.myandroidapp_1021.feature.otherpicking.domain.model

import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingDetailStatus
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingSourceType
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingStatus

data class MOtherPickingOrder(
    val pickingOrderNo: String,                // 拣选单号
    val upstreamType: EOtherPickingSourceType, // 上游类型
    val upstreamNo: String,                    // 上游单号
    val workshop: String,                      // 车间
    val workGroup: String,                     // 工班
    val plannedDate: String,                   // 计划日期
    val closed: Boolean,                       // 是否关单
    val details: List<MOtherPickingDetail>     // 单据明细
) {
    // 明细总数
    val totalCount: Int
        get() = details.size

    // 已完成数量
    val completedCount: Int
        get() = details.count { it.status == EOtherPickingDetailStatus.PICKED }

    // 待处理数量
    val pendingCount: Int
        get() = details.count { it.status == EOtherPickingDetailStatus.UNPICKED }

    // 状态
    val status: EOtherPickingStatus
        get() = when {
            closed -> EOtherPickingStatus.CLOSED
            details.isEmpty() -> EOtherPickingStatus.PENDING
            details.all { it.status == EOtherPickingDetailStatus.PICKED } -> EOtherPickingStatus.COMPLETED
            details.any { it.status == EOtherPickingDetailStatus.PICKED } -> EOtherPickingStatus.PARTIALLY
            else -> EOtherPickingStatus.PENDING
        }
}
