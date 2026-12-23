package com.hxb.myandroidapp_1021.feature.putaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDPutawayOrder(
    val inboundOrderNo: String,      // 入库单号
    val orderNo: String,             // 上架单号
    val status: String,              // 上架状态
    val operator: String? = null,    // 上架人
    val putawayTime: String? = null, // 上架时间
    val warehouse: String? = null,   // 仓库
    val completedCount: Int = 0,     // 已上架数量
    val totalCount: Int = 0          // 明细总数
)
