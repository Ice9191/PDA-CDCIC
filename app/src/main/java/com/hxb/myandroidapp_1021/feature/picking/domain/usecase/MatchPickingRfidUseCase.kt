package com.hxb.myandroidapp_1021.feature.picking.domain.usecase

import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingDetailStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingOrder
import javax.inject.Inject

class MatchPickingRfidUseCase @Inject constructor() {
    // 只匹配本次尚未读到的待拣选明细
    operator fun invoke(order: MPickingOrder, rfid: String, readLines: Set<Int>): Int? =
        order.details.firstOrNull {
            it.status == EPickingDetailStatus.UNPICKED && it.rfid == rfid && it.lineNo !in readLines
        }?.lineNo
}
