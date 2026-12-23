package com.hxb.myandroidapp_1021.feature.returns.domain.repository

import com.hxb.myandroidapp_1021.feature.returns.domain.enums.EReturnOrderStatus
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnConfirmRequest
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnOrder
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnPage

interface ReturnRepository {
    suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: EReturnOrderStatus?
    ): MReturnPage

    suspend fun loadOrder(orderNo: String): MReturnOrder

    suspend fun findRfidByEpc(epc: String): String?

    suspend fun confirm(request: MReturnConfirmRequest): MReturnOrder
}
