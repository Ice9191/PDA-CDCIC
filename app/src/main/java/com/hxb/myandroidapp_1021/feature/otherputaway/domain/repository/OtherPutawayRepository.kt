package com.hxb.myandroidapp_1021.feature.otherputaway.domain.repository

import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawaySourceType
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawayStatus
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayOrder
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayPage

interface OtherPutawayRepository {
    suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: EOtherPutawayStatus?,
        upstreamType: EOtherPutawaySourceType?
    ): MOtherPutawayPage

    suspend fun loadOrder(orderNo: String): MOtherPutawayOrder

    suspend fun findRfidByEpc(epc: String): String?

    suspend fun confirm(request: MOtherPutawayConfirmRequest): MOtherPutawayOrder
}
