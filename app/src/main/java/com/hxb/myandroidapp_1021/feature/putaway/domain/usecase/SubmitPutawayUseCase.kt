package com.hxb.myandroidapp_1021.feature.putaway.domain.usecase

import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayConfirmResult
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayDetail
import com.hxb.myandroidapp_1021.feature.putaway.domain.repository.PutawayRepository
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
        require(batch.isNotEmpty()) { "请先扫描待上架物资的 RFID" }
        require(batch.all { it.orderNo == orderNo && it.lineNo.isNotBlank() && it.rfid.isNotBlank() }) {
            "上架明细与当前单据不符，请重新进入单据"
        }
        require(batch.distinctBy { it.lineNo }.size == batch.size) { "上架行号重复，请重新进入单据" }
        return repository.confirmPutaway(orderNo, location, batch)
    }
}
