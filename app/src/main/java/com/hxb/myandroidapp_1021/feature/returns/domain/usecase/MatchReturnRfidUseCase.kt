package com.hxb.myandroidapp_1021.feature.returns.domain.usecase

import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnOrder
import javax.inject.Inject

class MatchReturnRfidUseCase @Inject constructor() {
    operator fun invoke(order: MReturnOrder, rfid: String, readLines: Set<Int>): Int? =
        order.details.firstOrNull {
            it.rfid == rfid && it.canPutaway && it.lineNo !in readLines
        }?.lineNo
}
