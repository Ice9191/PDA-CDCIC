package com.hxb.myandroidapp_1021.feature.returns.domain.usecase

import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnConfirmRequest
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnLine
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnOrder
import com.hxb.myandroidapp_1021.feature.returns.domain.repository.ReturnRepository
import com.hxb.myandroidapp_1021.feedback.business.returns.ReturnServiceError
import com.hxb.myandroidapp_1021.feedback.other.ServiceException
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
        if (lines.isEmpty() || lines.size != lineNos.size) {
            throw ServiceException(ReturnServiceError.INVALID_LINES)
        }
        return repository.confirm(
            MReturnConfirmRequest(
                orderNo = order.orderNo,
                locationCode = location,
                items = lines.map { MReturnLine(lineNo = it.lineNo, rfid = it.rfid) }
            )
        )
    }
}
