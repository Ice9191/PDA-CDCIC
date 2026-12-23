package com.hxb.myandroidapp_1021.feature.otherpicking.domain.usecase

import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingDetailStatus
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingOrder
import javax.inject.Inject

class MatchOtherPickingRfidUseCase @Inject constructor() {
    operator fun invoke(order: MOtherPickingOrder, rfid: String, readLines: Set<Int>): Int? =
        order.details.firstOrNull {
            it.rfid == rfid && it.status == EOtherPickingDetailStatus.UNPICKED && it.lineNo !in readLines
        }?.lineNo
}
