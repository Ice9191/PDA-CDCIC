package com.hxb.myandroidapp_1021.feature.otherpicking.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.otherpicking.data.model.MDOtherPickingDetail
import com.hxb.myandroidapp_1021.feature.otherpicking.data.model.MDOtherPickingOrder
import com.hxb.myandroidapp_1021.feature.otherpicking.data.model.MROtherPickingConfirm
import com.hxb.myandroidapp_1021.feature.otherpicking.data.model.MROtherPickingOrder
import com.hxb.myandroidapp_1021.feature.otherpicking.data.model.MROtherPickingQuery
import com.hxb.myandroidapp_1021.feature.otherpicking.data.model.MROtherPickingRfid
import com.hxb.myandroidapp_1021.feature.otherpicking.data.remote.OtherPickingApi
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingDetailStatus
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingSourceType
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.enums.EOtherPickingStatus
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingDetail
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingOrder
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingPage
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.repository.OtherPickingRepository
import com.hxb.myandroidapp_1021.feedback.business.otherpicking.OtherPickingApiError
import javax.inject.Inject

class OtherPickingRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : OtherPickingRepository {
    override suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: EOtherPickingStatus?,
        upstreamType: EOtherPickingSourceType?
    ): MOtherPickingPage {
        val request = MROtherPickingQuery(
            keyword = keyword.trim().ifEmpty { null },
            status = status?.name,
            upstreamType = upstreamType?.name,
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(OtherPickingApi::class.java)
        val res = httpClient.request(api.query(request), expectedStatus = 200)
            ?: throw NetworkException(OtherPickingApiError.ORDER_LIST_DATA_NULL)
        return MOtherPickingPage(
            records = res.rows.map { it.toDomain() },
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }

    override suspend fun loadOrder(orderNo: String): MOtherPickingOrder {
        val request = MROtherPickingOrder(orderNo = orderNo)
        val api = httpClient.retrofit.create(OtherPickingApi::class.java)
        val res = httpClient.request(api.detail(request), expectedStatus = 200)
            ?: throw NetworkException(OtherPickingApiError.ORDER_DETAIL_DATA_NULL)
        if (res.pickingOrderNo != orderNo) throw NetworkException(OtherPickingApiError.ORDER_NO_MISMATCH)
        return res.toDomain()
    }

    override suspend fun findRfidByEpc(epc: String): String? {
        val request = MROtherPickingRfid(epc = epc)
        val api = httpClient.retrofit.create(OtherPickingApi::class.java)
        val res = httpClient.request(api.queryRfid(request), expectedStatus = 200)
        return res
    }

    override suspend fun confirm(request: MOtherPickingConfirmRequest): MOtherPickingOrder {
        val api = httpClient.retrofit.create(OtherPickingApi::class.java)
        val res = httpClient.request(api.confirm(request.toRequest()), expectedStatus = 200)
            ?: throw NetworkException(OtherPickingApiError.CONFIRM_DATA_NULL)
        // 仅接受服务端已确认本批全部明细的完整单据
        val confirmed = request.rfids.all { rfid ->
            res.details.any { it.rfid == rfid && it.status == EOtherPickingDetailStatus.PICKED.name }
        }
        if (res.pickingOrderNo != request.orderNo || !confirmed) throw NetworkException(
            OtherPickingApiError.INVALID_CONFIRM_RESULT
        )
        return res.toDomain()
    }

    private fun MDOtherPickingOrder.toDomain(): MOtherPickingOrder {
        if (pickingOrderNo.isBlank() || details.any { it.rfid.isBlank() } ||
            details.distinctBy { it.lineNo }.size != details.size ||
            details.distinctBy { it.rfid }.size != details.size
        ) {
            throw NetworkException(OtherPickingApiError.INVALID_ORDER_DETAILS)
        }
        return MOtherPickingOrder(
            pickingOrderNo = pickingOrderNo,
            upstreamType = EOtherPickingSourceType.entries.firstOrNull { it.name == upstreamType }
                ?: throw NetworkException(OtherPickingApiError.INVALID_SOURCE_TYPE),
            upstreamNo = upstreamNo,
            workshop = workshop,
            workGroup = workGroup,
            plannedDate = plannedDate,
            closed = closed,
            details = details.map { it.toDomain() }
        )
    }

    private fun MDOtherPickingDetail.toDomain() = MOtherPickingDetail(
        lineNo = lineNo,
        rfid = rfid,
        itemCode = itemCode,
        description = description,
        unit = unit,
        batchNo = batchNo,
        warehouse = warehouse,
        location = location,
        status = EOtherPickingDetailStatus.entries.firstOrNull { it.name == status }
            ?: throw NetworkException(OtherPickingApiError.INVALID_DETAIL_STATUS)
    )

    private fun MOtherPickingConfirmRequest.toRequest() = MROtherPickingConfirm(
        orderNo = orderNo,
        rfids = rfids
    )
}
