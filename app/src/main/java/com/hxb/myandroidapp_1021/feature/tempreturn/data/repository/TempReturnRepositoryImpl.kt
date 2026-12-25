package com.hxb.myandroidapp_1021.feature.tempreturn.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.tempreturn.data.model.MDTempReturnDetail
import com.hxb.myandroidapp_1021.feature.tempreturn.data.model.MDTempReturnOrder
import com.hxb.myandroidapp_1021.feature.tempreturn.data.model.MRTempReturnConfirm
import com.hxb.myandroidapp_1021.feature.tempreturn.data.model.MRTempReturnOrder
import com.hxb.myandroidapp_1021.feature.tempreturn.data.model.MRTempReturnQuery
import com.hxb.myandroidapp_1021.feature.tempreturn.data.remote.TempReturnApi
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.enums.ETempReturnDetailStatus
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.enums.ETempReturnStatus
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.model.MTempReturnConfirmRequest
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.model.MTempReturnDetail
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.model.MTempReturnOrder
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.model.MTempReturnPage
import com.hxb.myandroidapp_1021.feature.tempreturn.domain.repository.TempReturnRepository
import com.hxb.myandroidapp_1021.feedback.business.tempreturn.TempReturnApiError
import javax.inject.Inject

class TempReturnRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : TempReturnRepository {
    override suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: ETempReturnStatus?
    ): MTempReturnPage {
        val request = MRTempReturnQuery(
            keyword = keyword.trim().ifEmpty { null },
            status = status?.name,
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(TempReturnApi::class.java)
        val res = httpClient.request(api.query(request), expectedStatus = 200)
            ?: throw NetworkException(TempReturnApiError.ORDER_LIST_DATA_NULL)
        return MTempReturnPage(
            records = res.rows.map { it.toDomain() },
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }

    override suspend fun loadOrder(orderNo: String): MTempReturnOrder {
        val request = MRTempReturnOrder(orderNo = orderNo)
        val api = httpClient.retrofit.create(TempReturnApi::class.java)
        val res = httpClient.request(api.detail(request), expectedStatus = 200)
            ?: throw NetworkException(TempReturnApiError.ORDER_DETAIL_DATA_NULL)
        if (res.orderNo != orderNo) throw NetworkException(TempReturnApiError.ORDER_NO_MISMATCH)
        return res.toDomain()
    }

    override suspend fun confirm(request: MTempReturnConfirmRequest): MTempReturnOrder {
        val api = httpClient.retrofit.create(TempReturnApi::class.java)
        val res = httpClient.request(api.confirm(request.toRequest()), expectedStatus = 200)
            ?: throw NetworkException(TempReturnApiError.CONFIRM_DATA_NULL)
        // 仅接受服务端已确认本批全部明细的完整单据
        val confirmed = res.details.any {
            it.lineNo == request.lineNo && it.rfid == request.rfid &&
                it.status == ETempReturnDetailStatus.RETURNED.name
        }
        if (res.orderNo != request.orderNo || !confirmed) throw NetworkException(TempReturnApiError.INVALID_CONFIRM_RESULT)
        return res.toDomain()
    }

    private fun MDTempReturnOrder.toDomain(): MTempReturnOrder {
        if (orderNo.isBlank() || details.any { it.rfid.isBlank() || it.orderNo != orderNo } ||
            details.distinctBy { it.lineNo }.size != details.size ||
            details.distinctBy { it.rfid }.size != details.size
        ) {
            throw NetworkException(TempReturnApiError.INVALID_ORDER_DETAILS)
        }
        return MTempReturnOrder(
            orderNo = orderNo,
            borrowOrderNo = borrowOrderNo,
            status = ETempReturnStatus.entries.firstOrNull { it.name == status }
                ?: throw NetworkException(TempReturnApiError.INVALID_ORDER_STATUS),
            workOrderNo = workOrderNo,
            workshop = workshop,
            workGroup = workGroup,
            borrower = borrower,
            returner = returner,
            returnTime = returnTime,
            returnLocation = returnLocation,
            remark = remark,
            createdBy = createdBy,
            createdAt = createdAt,
            updatedBy = updatedBy,
            updatedAt = updatedAt,
            details = details.map { it.toDomain() }
        )
    }

    private fun MDTempReturnDetail.toDomain() = MTempReturnDetail(
        orderNo = orderNo,
        lineNo = lineNo,
        status = ETempReturnDetailStatus.entries.firstOrNull { it.name == status }
            ?: throw NetworkException(TempReturnApiError.INVALID_DETAIL_STATUS),
        rfid = rfid,
        itemCode = itemCode,
        description = description,
        unit = unit,
        createdBy = createdBy,
        createdAt = createdAt,
        updatedBy = updatedBy,
        updatedAt = updatedAt
    )

    private fun MTempReturnConfirmRequest.toRequest() = MRTempReturnConfirm(
        orderNo = orderNo,
        lineNo = lineNo,
        rfid = rfid,
        returner = returner,
        workOrderNo = workOrderNo,
        returnLocation = returnLocation,
        remark = remark
    )
}
