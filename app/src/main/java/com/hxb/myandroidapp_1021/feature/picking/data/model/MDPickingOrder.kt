package com.hxb.myandroidapp_1021.feature.picking.data.model

import kotlinx.serialization.Serializable

/**
 * 拣选单响应数据
 */
@Serializable
data class MDPickingOrder(
    val borrowOrderNo: String,             // 借用单号
    val orderNo: String,                   // 拣选单号
    val workshop: String,                  // 车间
    val workGroup: String,                 // 工班
    val borrower: String,                  // 借用人
    val plannedDate: String,               // 计划日期
    val createdBy: String,                 // 创建人
    val createdAt: String,                 // 创建时间
    val updatedBy: String,                 // 更新人
    val updatedAt: String,                 // 更新时间
    val status: String,                    // 单据状态
    val totalCount: Int,                   // 工器具总数
    val pickedCount: Int,                  // 已拣选数量
    val pendingCount: Int,                 // 待拣选数量
    val details: List<MDPickingDetail>     // 拣选明细
)