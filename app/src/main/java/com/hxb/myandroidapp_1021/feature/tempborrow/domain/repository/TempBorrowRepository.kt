package com.hxb.myandroidapp_1021.feature.tempborrow.domain.repository

import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowStatus
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowConfirmRequest
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowCreateRequest
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowOptions
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowOrder
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowPage

interface TempBorrowRepository {
    suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: ETempBorrowStatus?
    ): MTempBorrowPage

    suspend fun loadOrder(orderNo: String): MTempBorrowOrder

    suspend fun loadOptions(): MTempBorrowOptions

    suspend fun createOrder(request: MTempBorrowCreateRequest): MTempBorrowOrder

    suspend fun confirm(request: MTempBorrowConfirmRequest): MTempBorrowOrder
}
