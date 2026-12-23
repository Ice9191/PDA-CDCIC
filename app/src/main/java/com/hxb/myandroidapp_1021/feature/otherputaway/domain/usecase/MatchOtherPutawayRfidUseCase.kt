package com.hxb.myandroidapp_1021.feature.otherputaway.domain.usecase

import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawayDetailStatus
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayOrder
import javax.inject.Inject

class MatchOtherPutawayRfidUseCase @Inject constructor() {
    operator fun invoke(order: MOtherPutawayOrder, rfid: String, readLines: Set<Int>): Int? =
        order.details.firstOrNull {
            it.rfid == rfid && it.status == EOtherPutawayDetailStatus.PENDING && it.lineNo !in readLines
        }?.lineNo
}
