package com.hxb.myandroidapp_1021.feature.otherpicking.domain.repository

import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingSourceType
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingStatus
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingOrder
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingPage

interface OtherPickingRepository {
    suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: EOtherPickingStatus?,
        upstreamType: EOtherPickingSourceType?
    ): MOtherPickingPage

    suspend fun loadOrder(orderNo: String): MOtherPickingOrder

    suspend fun findRfidByEpc(epc: String): String?

    suspend fun confirm(request: MOtherPickingConfirmRequest): MOtherPickingOrder
}
