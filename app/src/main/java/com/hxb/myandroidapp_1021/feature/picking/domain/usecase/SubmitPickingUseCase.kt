package com.hxb.myandroidapp_1021.feature.picking.domain.usecase

import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingDetailStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingConfirmRequest
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingOrder
import com.hxb.myandroidapp_1021.feature.picking.domain.repository.PickingRepository
import javax.inject.Inject

class SubmitPickingUseCase @Inject constructor(
    private val pickingRepository: PickingRepository
) {
    /**
     * 提交本批次拣选，成功后返回更新后的订单，失败返回null。
     */
    suspend operator fun invoke(
        order: MPickingOrder,
        rfids: List<String>
    ): MPickingOrder? {
        val request = MPickingConfirmRequest(
            orderNo = order.orderNo,
            rfids = rfids
        )
        val res = pickingRepository.submitPicking(request)
        if (!res) return null
        return markPicked(order, rfids.toSet())
    }

    /**
     * 仅更新本批次命中的未拣选明细，再根据更新后的明细汇总单据状态。
     */
    private fun markPicked(order: MPickingOrder, rfids: Set<String>): MPickingOrder {
        if (order.status == EPickingStatus.CLOSED) return order

        val updatedDetails = order.details.map { detail ->
            if (detail.rfid in rfids && detail.status == EPickingDetailStatus.UNPICKED) {
                detail.copy(status = EPickingDetailStatus.PICKED)
            } else {
                detail
            }
        }
        val updatedOrder = order.copy(details = updatedDetails)
        return updatedOrder.copy(status = updatedOrder.toPickingStatus())
    }
}