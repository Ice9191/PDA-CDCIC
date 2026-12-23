package com.hxb.myandroidapp_1021.feature.otherputaway.domain.model

import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawayDetailStatus
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawaySourceType
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawayStatus

data class MOtherPutawayOrder(
    val putawayOrderNo: String,                // 上架单号
    val upstreamType: EOtherPutawaySourceType, // 上游类型
    val upstreamNo: String,                    // 上游单号
    val createdAt: String,                     // 创建时间
    val closed: Boolean,                       // 是否关单
    val details: List<MOtherPutawayDetail>     // 单据明细
) {
    // 明细总数
    val totalCount: Int get() = details.size
    // 已完成数量
    val completedCount: Int get() = details.count { it.status == EOtherPutawayDetailStatus.COMPLETED }
    // 待处理数量
    val pendingCount: Int get() = details.count { it.status == EOtherPutawayDetailStatus.PENDING }

    // 状态
    val status: EOtherPutawayStatus
        get() = when {
            closed -> EOtherPutawayStatus.CLOSED
            details.isNotEmpty() && completedCount == details.size -> EOtherPutawayStatus.COMPLETED
            completedCount > 0 -> EOtherPutawayStatus.PARTIALLY
            else -> EOtherPutawayStatus.PENDING
        }
}
