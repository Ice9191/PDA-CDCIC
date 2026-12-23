package com.hxb.myandroidapp_1021.feature.otherpicking.domain.usecase

import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingDetailStatus
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingOrder
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.repository.OtherPickingRepository
import javax.inject.Inject

class SubmitOtherPickingUseCase @Inject constructor(
    private val repository: OtherPickingRepository
) {
    suspend operator fun invoke(
        order: MOtherPickingOrder,
        lineNos: Set<Int>
    ): MOtherPickingOrder {
        val lines = order.details.filter { it.lineNo in lineNos && it.status == EOtherPickingDetailStatus.UNPICKED }
        require(lines.isNotEmpty() && lines.size == lineNos.size)
        return repository.confirm(
            MOtherPickingConfirmRequest(
                orderNo = order.pickingOrderNo,
                rfids = lines.map { it.rfid }
            )
        )
    }
}
