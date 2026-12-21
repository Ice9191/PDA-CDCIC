package com.hxb.myandroidapp_1021.feature.picking.domain.model

import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingDetailStatus

/**
 * 拣选单明细
 */
data class MPickingDetail(
    val orderNo: String,                // 拣选单号
    val lineNo: Int,                    // 拣选单行号
    val rfid: String,                   // RFID 编码
    val itemCode: String,               // 物料编码
    val description: String,            // 物料描述
    val unit: String,                   // 计量单位
    val batchNo: String,                // 批次号
    val warehouse: String,              // 仓库
    val location: String,               // 库位
    val createdBy: String,              // 创建人
    val createdAt: String,              // 创建时间
    val updatedBy: String,              // 更新人
    val updatedAt: String,              // 更新时间
    val status: EPickingDetailStatus    // 明细状态
)
