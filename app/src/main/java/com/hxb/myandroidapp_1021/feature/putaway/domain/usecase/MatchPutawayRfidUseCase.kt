package com.hxb.myandroidapp_1021.feature.putaway.domain.usecase

import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayDetail
import javax.inject.Inject

class MatchPutawayRfidUseCase @Inject constructor() {
    // 只接收当前筛选结果中尚未读到的待上架标签
    operator fun invoke(details: List<MPutawayDetail>, rfid: String, scannedRfids: Set<String>): Boolean =
        rfid !in scannedRfids && details.any { !it.isCompleted && it.rfid == rfid }
}
