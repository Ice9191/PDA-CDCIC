package com.hxb.myandroidapp_1021.feature.otherputaway.domain.usecase

import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawayDetailStatus
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayLine
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayOrder
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.repository.OtherPutawayRepository
import com.hxb.myandroidapp_1021.feedback.business.otherputaway.OtherPutawayServiceError
import com.hxb.myandroidapp_1021.feedback.other.ServiceException
import javax.inject.Inject

class SubmitOtherPutawayUseCase @Inject constructor(
    private val repository: OtherPutawayRepository
) {
    suspend operator fun invoke(
        order: MOtherPutawayOrder,
        lineNos: Set<Int>,
        location: String
    ): MOtherPutawayOrder {
        val lines = order.details.filter { it.lineNo in lineNos && it.status == EOtherPutawayDetailStatus.PENDING }
        if (lines.isEmpty() || lines.size != lineNos.size) {
            throw ServiceException(OtherPutawayServiceError.INVALID_LINES)
        }
        return repository.confirm(
            MOtherPutawayConfirmRequest(
                orderNo = order.putawayOrderNo,
                locationCode = location,
                items = lines.map { MOtherPutawayLine(lineNo = it.lineNo, rfid = it.rfid) }
            )
        )
    }
}
