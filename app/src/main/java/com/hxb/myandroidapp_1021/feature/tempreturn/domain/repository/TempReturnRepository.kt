package com.hxb.myandroidapp_1021.feature.tempreturn.domain.repository

import com.hxb.myandroidapp_1021.feature.tempreturn.domain.enums.ETempReturnStatus
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.model.MTempReturnConfirmRequest
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.model.MTempReturnOrder
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.model.MTempReturnPage

interface TempReturnRepository {
    suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: ETempReturnStatus?
    ): MTempReturnPage

    suspend fun loadOrder(orderNo: String): MTempReturnOrder

    suspend fun confirm(request: MTempReturnConfirmRequest): MTempReturnOrder
}
