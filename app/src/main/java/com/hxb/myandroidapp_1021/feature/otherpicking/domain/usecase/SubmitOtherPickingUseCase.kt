package com.hxb.myandroidapp_1021.feature.otherpicking.domain.usecase

import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingDetailStatus
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingOrder
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.repository.OtherPickingRepository
import com.hxb.myandroidapp_1021.feedback.business.otherpicking.OtherPickingServiceError
import com.hxb.myandroidapp_1021.feedback.other.ServiceException
import javax.inject.Inject

class SubmitOtherPickingUseCase @Inject constructor(
    private val repository: OtherPickingRepository
) {
    suspend operator fun invoke(
        order: MOtherPickingOrder,
        lineNos: Set<Int>
    ): MOtherPickingOrder {
        val lines = order.details.filter { it.lineNo in lineNos && it.status == EOtherPickingDetailStatus.UNPICKED }
        if (lines.isEmpty() || lines.size != lineNos.size) {
            throw ServiceException(OtherPickingServiceError.INVALID_LINES)
        }
        return repository.confirm(
            MOtherPickingConfirmRequest(
                orderNo = order.pickingOrderNo,
                rfids = lines.map { it.rfid }
            )
        )
    }
}
