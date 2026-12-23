package com.hxb.myandroidapp_1021.feature.otherputaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDOtherPutawayOrder(
    val putawayOrderNo: String,             // 上架单号
    val upstreamType: String,               // 上游类型
    val upstreamNo: String,                 // 上游单号
    val createdAt: String,                  // 创建时间
    val closed: Boolean,                    // 是否关单
    val details: List<MDOtherPutawayDetail> // 单据明细
)
