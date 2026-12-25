package com.hxb.myandroidapp_1021.feature.otherputaway.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MDOtherPutawayDetail
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MDOtherPutawayOrder
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MROtherPutawayConfirm
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MROtherPutawayLine
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MROtherPutawayOrder
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MROtherPutawayQuery
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MROtherPutawayRfid
import com.hxb.myandroidapp_1021.feature.otherputaway.data.remote.OtherPutawayApi
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawayDetailStatus
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawaySourceType
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawayStatus
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayDetail
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayLine
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayOrder
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayPage
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.repository.OtherPutawayRepository
import com.hxb.myandroidapp_1021.feedback.business.otherputaway.OtherPutawayApiError
import javax.inject.Inject

class OtherPutawayRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : OtherPutawayRepository {
    override suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: EOtherPutawayStatus?,
        upstreamType: EOtherPutawaySourceType?
    ): MOtherPutawayPage {
        val request = MROtherPutawayQuery(
            keyword = keyword.trim().ifEmpty { null },
            status = status?.name,
            upstreamType = upstreamType?.name,
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(OtherPutawayApi::class.java)
        val res = httpClient.request(api.query(request), expectedStatus = 200)
            ?: throw NetworkException(OtherPutawayApiError.ORDER_LIST_DATA_NULL)
        return MOtherPutawayPage(
            records = res.rows.map { it.toDomain() },
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }

    override suspend fun loadOrder(orderNo: String): MOtherPutawayOrder {
        val request = MROtherPutawayOrder(orderNo = orderNo)
        val api = httpClient.retrofit.create(OtherPutawayApi::class.java)
        val res = httpClient.request(api.detail(request), expectedStatus = 200)
            ?: throw NetworkException(OtherPutawayApiError.ORDER_DETAIL_DATA_NULL)
        if (res.putawayOrderNo != orderNo) throw NetworkException(OtherPutawayApiError.ORDER_NO_MISMATCH)
        return res.toDomain()
    }

    override suspend fun findRfidByEpc(epc: String): String? {
        val request = MROtherPutawayRfid(epc = epc)
        val api = httpClient.retrofit.create(OtherPutawayApi::class.java)
        val res = httpClient.request(api.queryRfid(request), expectedStatus = 200)
        return res
    }

    override suspend fun confirm(request: MOtherPutawayConfirmRequest): MOtherPutawayOrder {
        val api = httpClient.retrofit.create(OtherPutawayApi::class.java)
        val res = httpClient.request(api.confirm(request.toRequest()), expectedStatus = 200)
            ?: throw NetworkException(OtherPutawayApiError.CONFIRM_DATA_NULL)
        // 仅接受服务端已确认本批全部明细的完整单据
        val confirmed = request.items.all { item ->
            res.details.any {
                it.lineNo == item.lineNo && it.rfid == item.rfid &&
                    it.status == EOtherPutawayDetailStatus.COMPLETED.name && it.actualLocation == request.locationCode
            }
        }
        if (res.putawayOrderNo != request.orderNo || !confirmed) throw NetworkException(OtherPutawayApiError.INVALID_CONFIRM_RESULT)
        return res.toDomain()
    }

    private fun MDOtherPutawayOrder.toDomain(): MOtherPutawayOrder {
        if (putawayOrderNo.isBlank() || details.any { it.rfid.isBlank() } ||
            details.distinctBy { it.lineNo }.size != details.size ||
            details.distinctBy { it.rfid }.size != details.size
        ) {
            throw NetworkException(OtherPutawayApiError.INVALID_ORDER_DETAILS)
        }
        return MOtherPutawayOrder(
            putawayOrderNo = putawayOrderNo,
            upstreamType = EOtherPutawaySourceType.entries.firstOrNull { it.name == upstreamType }
                ?: throw NetworkException(OtherPutawayApiError.INVALID_SOURCE_TYPE),
            upstreamNo = upstreamNo,
            createdAt = createdAt,
            closed = closed,
            details = details.map { it.toDomain() }
        )
    }

    private fun MDOtherPutawayDetail.toDomain() = MOtherPutawayDetail(
        lineNo = lineNo,
        rfid = rfid,
        itemCode = itemCode,
        description = description,
        unit = unit,
        location = location,
        actualLocation = actualLocation,
        status = EOtherPutawayDetailStatus.entries.firstOrNull { it.name == status }
            ?: throw NetworkException(OtherPutawayApiError.INVALID_DETAIL_STATUS)
    )

    private fun MOtherPutawayLine.toRequest() = MROtherPutawayLine(
        lineNo = lineNo,
        rfid = rfid
    )

    private fun MOtherPutawayConfirmRequest.toRequest() = MROtherPutawayConfirm(
        orderNo = orderNo,
        locationCode = locationCode,
        items = items.map { it.toRequest() }
    )
}
