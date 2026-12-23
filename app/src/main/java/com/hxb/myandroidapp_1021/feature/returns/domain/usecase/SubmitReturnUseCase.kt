package com.hxb.myandroidapp_1021.feature.returns.domain.usecase

import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnConfirmRequest
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnLine
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnOrder
import com.hxb.myandroidapp_1021.feature.returns.domain.repository.ReturnRepository
import javax.inject.Inject

class SubmitReturnUseCase @Inject constructor(
    private val repository: ReturnRepository
) {
    suspend operator fun invoke(
        order: MReturnOrder,
        lineNos: Set<Int>,
        location: String
    ): MReturnOrder {
        val lines = order.details.filter { it.lineNo in lineNos && it.canPutaway }
        require(lines.isNotEmpty() && lines.size == lineNos.size)
        return repository.confirm(
            MReturnConfirmRequest(
                orderNo = order.orderNo,
                locationCode = location,
                items = lines.map { MReturnLine(lineNo = it.lineNo, rfid = it.rfid) }
            )
        )
    }
}
