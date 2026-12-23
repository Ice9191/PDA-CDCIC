package com.hxb.myandroidapp_1021.feature.returns.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.enums.NetworkError
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.returns.data.model.MDReturnDetail
import com.hxb.myandroidapp_1021.feature.returns.data.model.MDReturnOrder
import com.hxb.myandroidapp_1021.feature.returns.data.model.MRReturnConfirm
import com.hxb.myandroidapp_1021.feature.returns.data.model.MRReturnLine
import com.hxb.myandroidapp_1021.feature.returns.data.model.MRReturnOrder
import com.hxb.myandroidapp_1021.feature.returns.data.model.MRReturnQuery
import com.hxb.myandroidapp_1021.feature.returns.data.model.MRReturnRfid
import com.hxb.myandroidapp_1021.feature.returns.data.remote.ReturnApi
import com.hxb.myandroidapp_1021.feature.returns.domain.enums.EReturnDetailStatus
import com.hxb.myandroidapp_1021.feature.returns.domain.enums.EReturnOrderStatus
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnConfirmRequest
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnDetail
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnLine
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnOrder
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnPage
import com.hxb.myandroidapp_1021.feature.returns.domain.repository.ReturnRepository
import javax.inject.Inject

class ReturnRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : ReturnRepository {
    override suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: EReturnOrderStatus?
    ): MReturnPage {
        val request = MRReturnQuery(
            keyword = keyword.trim().ifEmpty { null },
            status = status?.name,
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(ReturnApi::class.java)
        val res = httpClient.request(api.query(request), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        return MReturnPage(
            records = res.rows.map { it.toDomain() },
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }

    override suspend fun loadOrder(orderNo: String): MReturnOrder {
        val request = MRReturnOrder(orderNo = orderNo)
        val api = httpClient.retrofit.create(ReturnApi::class.java)
        val res = httpClient.request(api.detail(request), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        if (res.orderNo != orderNo) throw NetworkException(NetworkError.INVALID_RESPONSE)
        return res.toDomain()
    }

    override suspend fun findRfidByEpc(epc: String): String? {
        val request = MRReturnRfid(epc = epc)
        val api = httpClient.retrofit.create(ReturnApi::class.java)
        val res = httpClient.request(api.queryRfid(request), expectedStatus = 200)
        return res
    }

    override suspend fun confirm(request: MReturnConfirmRequest): MReturnOrder {
        val api = httpClient.retrofit.create(ReturnApi::class.java)
        val res = httpClient.request(api.confirm(request.toRequest()), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        // 仅接受服务端已确认本批全部明细的完整单据
        val confirmed = request.items.all { item ->
            res.details.any {
                it.lineNo == item.lineNo && it.rfid == item.rfid &&
                        it.status == EReturnDetailStatus.COMPLETED.name && it.actualLocation == request.locationCode
            }
        }
        if (res.orderNo != request.orderNo || !confirmed) throw NetworkException(NetworkError.INVALID_RESPONSE)
        return res.toDomain()
    }

    private fun MDReturnOrder.toDomain(): MReturnOrder {
        if (orderNo.isBlank() || details.any { it.rfid.isBlank() || it.orderNo != orderNo } ||
            details.distinctBy { it.lineNo }.size != details.size ||
            details.distinctBy { it.rfid }.size != details.size
        ) {
            throw NetworkException(NetworkError.INVALID_RESPONSE)
        }
        return MReturnOrder(
            orderNo = orderNo,
            returnOrderNo = returnOrderNo,
            workOrderNo = workOrderNo,
            createdBy = createdBy,
            createdAt = createdAt,
            updatedBy = updatedBy,
            updatedAt = updatedAt,
            putawayBy = putawayBy,
            putawayAt = putawayAt,
            location = location,
            status = EReturnOrderStatus.entries.firstOrNull { it.name == status }
                ?: throw NetworkException(NetworkError.INVALID_RESPONSE),
            details = details.map { it.toDomain() }
        )
    }

    private fun MDReturnDetail.toDomain() = MReturnDetail(
        orderNo = orderNo,
        lineNo = lineNo,
        rfid = rfid,
        itemCode = itemCode,
        description = description,
        unit = unit,
        createdBy = createdBy,
        createdAt = createdAt,
        updatedBy = updatedBy,
        updatedAt = updatedAt,
        actualLocation = actualLocation,
        status = EReturnDetailStatus.entries.firstOrNull { it.name == status }
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
    )

    private fun MReturnLine.toRequest() = MRReturnLine(
        lineNo = lineNo,
        rfid = rfid
    )

    private fun MReturnConfirmRequest.toRequest() = MRReturnConfirm(
        orderNo = orderNo,
        locationCode = locationCode,
        items = items.map { it.toRequest() }
    )
}
