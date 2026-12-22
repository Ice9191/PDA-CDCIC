package com.hxb.myandroidapp_1021.feature.picking.domain.usecase

import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingConfirmRequest
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingOrder
import com.hxb.myandroidapp_1021.feature.picking.domain.repository.PickingRepository
import javax.inject.Inject

class SubmitPickingUseCase @Inject constructor(
    private val pickingRepository: PickingRepository
) {
    /**
     * 提交本批次拣选，返回后端更新后的订单
     */
    suspend operator fun invoke(
        order: MPickingOrder,
        rfids: List<String>
    ): MPickingOrder {
        val request = MPickingConfirmRequest(
            orderNo = order.orderNo,
            rfids = rfids
        )
        return pickingRepository.submitPicking(request)
    }
}