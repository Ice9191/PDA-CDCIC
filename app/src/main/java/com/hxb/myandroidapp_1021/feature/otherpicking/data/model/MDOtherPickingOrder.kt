package com.hxb.myandroidapp_1021.feature.otherpicking.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDOtherPickingOrder(
    val pickingOrderNo: String,             // 拣选单号
    val upstreamType: String,               // 上游类型
    val upstreamNo: String,                 // 上游单号
    val workshop: String,                   // 车间
    val workGroup: String,                  // 工班
    val plannedDate: String,                // 计划日期
    val closed: Boolean,                    // 是否关单
    val details: List<MDOtherPickingDetail> // 单据明细
)
