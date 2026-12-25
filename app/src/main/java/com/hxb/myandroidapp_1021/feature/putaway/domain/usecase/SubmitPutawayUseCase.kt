package com.hxb.myandroidapp_1021.feature.putaway.domain.usecase

import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayConfirmResult
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayDetail
import com.hxb.myandroidapp_1021.feature.putaway.domain.repository.PutawayRepository
import com.hxb.myandroidapp_1021.feedback.business.putaway.PutawayServiceError
import com.hxb.myandroidapp_1021.feedback.other.ServiceException
import javax.inject.Inject

class SubmitPutawayUseCase @Inject constructor(
    private val repository: PutawayRepository
) {
    suspend operator fun invoke(
        orderNo: String,
        location: String,
        details: List<MPutawayDetail>,
        scannedRfids: Set<String>
    ): List<MPutawayConfirmResult> {
        val batch = details.filter { !it.isCompleted && it.rfid in scannedRfids }
        if (batch.isEmpty()) {
            throw ServiceException(PutawayServiceError.EMPTY_BATCH)
        }
        if (batch.any { it.orderNo != orderNo || it.lineNo.isBlank() || it.rfid.isBlank() }) {
            throw ServiceException(PutawayServiceError.INVALID_DETAIL)
        }
        if (batch.distinctBy { it.lineNo }.size != batch.size) {
            throw ServiceException(PutawayServiceError.DUPLICATE_LINE_NO)
        }
        return repository.confirmPutaway(orderNo, location, batch)
    }
}
