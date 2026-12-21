package com.hxb.myandroidapp_1021.feature.picking.domain.model

import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingDetailStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingStatus

/**
 * 拣选单
 */
data class MPickingOrder(
    val borrowOrderNo: String,           // 借用单号
    val orderNo: String,                 // 拣选单号
    val workshop: String,                // 车间
    val workGroup: String,               // 工班
    val borrower: String,                // 借用人
    val plannedDate: String,             // 计划日期
    val createdBy: String,               // 创建人
    val createdAt: String,               // 创建时间
    val updatedBy: String,               // 更新人
    val updatedAt: String,               // 更新日期
    val status: EPickingStatus,          // 单据状态
    val details: List<MPickingDetail>    // 拣选明细
) {
    // 工器具总数
    val totalCount: Int get() = details.size

    // 已拣选数
    val pickedCount: Int get() = details.count { it.status == EPickingDetailStatus.PICKED }

    // 待拣选数
    val pendingCount: Int get() = details.count { it.status == EPickingDetailStatus.UNPICKED }

    /**
     * 根据当前单据的明细状态汇总拣选状态。
     * 已关闭的单据保持原状，空单据按未拣选处理。
     */
    fun toPickingStatus(): EPickingStatus = when {
        status == EPickingStatus.CLOSED -> EPickingStatus.CLOSED
        details.isEmpty() -> EPickingStatus.UNPICKED
        details.all { it.status == EPickingDetailStatus.PICKED } -> EPickingStatus.PICKED
        details.any { it.status == EPickingDetailStatus.PICKED } -> EPickingStatus.PARTIALLY_PICKED
        else -> EPickingStatus.UNPICKED
    }
}