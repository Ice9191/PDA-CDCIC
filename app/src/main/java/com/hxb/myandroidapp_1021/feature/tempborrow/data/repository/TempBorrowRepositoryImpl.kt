package com.hxb.myandroidapp_1021.feature.tempborrow.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.enums.NetworkError
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MDTempBorrowDetail
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MDTempBorrowInventoryItem
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MDTempBorrowOptions
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MDTempBorrowOrder
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MRTempBorrowConfirm
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MRTempBorrowCreate
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MRTempBorrowOrder
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MRTempBorrowQuery
import com.hxb.myandroidapp_1021.feature.tempborrow.data.remote.TempBorrowApi
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowDetailStatus
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.enums.ETempBorrowStatus
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowConfirmRequest
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowCreateRequest
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowDetail
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowInventoryItem
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowOptions
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowOrder
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowPage
import com.hxb.myandroidapp_1021.feature.tempborrow.domain.repository.TempBorrowRepository
import javax.inject.Inject

class TempBorrowRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : TempBorrowRepository {
    override suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: ETempBorrowStatus?
    ): MTempBorrowPage {
        val request = MRTempBorrowQuery(
            keyword = keyword.trim().ifEmpty { null },
            status = status?.name,
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(TempBorrowApi::class.java)
        val res = httpClient.request(api.query(request), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        return MTempBorrowPage(
            records = res.rows.map { it.toDomain() },
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }

    override suspend fun loadOrder(orderNo: String): MTempBorrowOrder {
        val request = MRTempBorrowOrder(orderNo = orderNo)
        val api = httpClient.retrofit.create(TempBorrowApi::class.java)
        val res = httpClient.request(api.detail(request), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        if (res.orderNo != orderNo) throw NetworkException(NetworkError.INVALID_RESPONSE)
        return res.toDomain()
    }

    override suspend fun loadOptions(): MTempBorrowOptions {
        val api = httpClient.retrofit.create(TempBorrowApi::class.java)
        val res = httpClient.request(api.options(), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        if (res.inventory.any { it.rfid.isBlank() } ||
            res.inventory.distinctBy { it.rfid }.size != res.inventory.size
        ) {
            throw NetworkException(NetworkError.INVALID_RESPONSE)
        }
        return res.toDomain()
    }

    override suspend fun createOrder(request: MTempBorrowCreateRequest): MTempBorrowOrder {
        val api = httpClient.retrofit.create(TempBorrowApi::class.java)
        val res = httpClient.request(api.create(request.toRequest()), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        if (res.orderNo.isBlank() || res.details.map { it.rfid }.toSet() != request.rfids.toSet()) {
            throw NetworkException(NetworkError.INVALID_RESPONSE)
        }
        return res.toDomain()
    }

    override suspend fun confirm(request: MTempBorrowConfirmRequest): MTempBorrowOrder {
        val api = httpClient.retrofit.create(TempBorrowApi::class.java)
        val res = httpClient.request(api.confirm(request.toRequest()), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        // 仅接受服务端已确认本批全部明细的完整单据
        val confirmed = res.details.any {
            it.lineNo == request.lineNo && it.rfid == request.rfid &&
                it.status == ETempBorrowDetailStatus.BORROWED.name
        }
        if (res.orderNo != request.orderNo || !confirmed) throw NetworkException(NetworkError.INVALID_RESPONSE)
        return res.toDomain()
    }

    private fun MDTempBorrowOrder.toDomain(): MTempBorrowOrder {
        if (orderNo.isBlank() || details.any { it.rfid.isBlank() || it.orderNo != orderNo } ||
            details.distinctBy { it.lineNo }.size != details.size ||
            details.distinctBy { it.rfid }.size != details.size
        ) {
            throw NetworkException(NetworkError.INVALID_RESPONSE)
        }
        return MTempBorrowOrder(
            orderNo = orderNo,
            status = ETempBorrowStatus.entries.firstOrNull { it.name == status }
                ?: throw NetworkException(NetworkError.INVALID_RESPONSE),
            workOrderNo = workOrderNo,
            borrower = borrower,
            workshop = workshop,
            workGroup = workGroup,
            borrowTime = borrowTime,
            remark = remark,
            createdBy = createdBy,
            createdAt = createdAt,
            updatedBy = updatedBy,
            updatedAt = updatedAt,
            details = details.map { it.toDomain() }
        )
    }

    private fun MDTempBorrowDetail.toDomain() = MTempBorrowDetail(
        orderNo = orderNo,
        lineNo = lineNo,
        status = ETempBorrowDetailStatus.entries.firstOrNull { it.name == status }
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE),
        rfid = rfid,
        itemCode = itemCode,
        description = description,
        unit = unit,
        createdBy = createdBy,
        createdAt = createdAt,
        updatedBy = updatedBy,
        updatedAt = updatedAt,
        picked = picked
    )

    private fun MTempBorrowCreateRequest.toRequest() = MRTempBorrowCreate(
        workOrderNo = workOrderNo,
        borrower = borrower,
        workshop = workshop,
        workGroup = workGroup,
        remark = remark,
        rfids = rfids
    )

    private fun MTempBorrowConfirmRequest.toRequest() = MRTempBorrowConfirm(
        orderNo = orderNo,
        lineNo = lineNo,
        rfid = rfid
    )

    private fun MDTempBorrowInventoryItem.toDomain() = MTempBorrowInventoryItem(
        rfid = rfid,
        itemCode = itemCode,
        description = description,
        unit = unit,
        location = location
    )

    private fun MDTempBorrowOptions.toDomain() = MTempBorrowOptions(
        workshops = workshops,
        workGroups = workGroups,
        borrowers = borrowers,
        inventory = inventory.map { it.toDomain() }
    )
}
