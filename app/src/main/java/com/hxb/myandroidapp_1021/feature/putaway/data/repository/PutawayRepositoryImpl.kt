package com.hxb.myandroidapp_1021.feature.putaway.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MDPutawayConfirmResult
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MDPutawayDetail
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MDPutawayOrder
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MRPutawayConfirm
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MRPutawayConfirmItem
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MRPutawayDetailQuery
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MRPutawayQuery
import com.hxb.myandroidapp_1021.feature.putaway.data.remote.PutawayApi
import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayDetailStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayOrderStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayConfirmResult
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayDetail
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayOrder
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayOrderPage
import com.hxb.myandroidapp_1021.feature.putaway.domain.repository.PutawayRepository
import com.hxb.myandroidapp_1021.feedback.business.putaway.PutawayApiError
import javax.inject.Inject

private const val DETAIL_PAGE_SIZE = 100

/**
 * 上架单列表、明细查询与批量确认
 */
class PutawayRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : PutawayRepository {
    override suspend fun loadPage(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: EPutawayOrderStatus?
    ): MPutawayOrderPage {
        val request = MRPutawayQuery(
            keyword = keyword.trim().takeIf { it.isNotEmpty() },
            status = status?.label,
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(PutawayApi::class.java)
        val res = httpClient.request(api.queryOrders(request), expectedStatus = 200)
            ?: throw NetworkException(PutawayApiError.ORDER_LIST_DATA_NULL)
        return MPutawayOrderPage(
            records = res.rows.map { it.toDomain() },
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }

    override suspend fun loadOrderDetails(orderNo: String): List<MPutawayDetail> {
        val api = httpClient.retrofit.create(PutawayApi::class.java)
        val collected = mutableListOf<MPutawayDetail>()
        var pageNo = 1
        while (true) {
            val request = MRPutawayDetailQuery(
                orderNo = orderNo,
                pageNo = pageNo,
                pageSize = DETAIL_PAGE_SIZE
            )
            val res = httpClient.request(api.queryDetails(request), expectedStatus = 200)
                ?: throw NetworkException(PutawayApiError.ORDER_DETAIL_DATA_NULL)
            val rows = res.rows.map { it.toDomain() }
            collected += rows
            if (collected.size >= res.total || rows.isEmpty()) break
            pageNo += 1
        }
        return collected
    }

    override suspend fun confirmPutaway(
        orderNo: String,
        location: String,
        details: List<MPutawayDetail>
    ): List<MPutawayConfirmResult> {
        val request = MRPutawayConfirm(
            orderNo = orderNo,
            location = location,
            items = details.map { MRPutawayConfirmItem(lineNo = it.lineNo, rfid = it.rfid) }
        )
        val api = httpClient.retrofit.create(PutawayApi::class.java)
        val lineNos = details.map { it.lineNo }.toSet()
        val res = httpClient.request(api.confirmPutaway(request), expectedStatus = 200) { data ->
            // 先核对完整批次，防止错单、重复行或漏行导致误删已读明细
            if (data == null || data.orderNo != orderNo ||
                data.results.size != lineNos.size ||
                data.results.map { it.lineNo }.toSet() != lineNos ||
                data.results.any { !it.success && it.message.isNullOrBlank() }
            ) {
                throw NetworkException(PutawayApiError.INVALID_SUBMIT_RESULT)
            }
        } ?: throw NetworkException(PutawayApiError.SUBMIT_DATA_NULL)
        return res.results.map { it.toDomain() }
    }

    private fun MDPutawayConfirmResult.toDomain() = MPutawayConfirmResult(
        lineNo = lineNo,
        success = success,
        message = message
    )

    private fun MDPutawayOrder.toDomain(): MPutawayOrder = MPutawayOrder(
        inboundOrderNo = inboundOrderNo,
        orderNo = orderNo,
        status = status.toOrderStatus(),
        operator = operator.orEmpty(),
        putawayTime = putawayTime.orEmpty(),
        warehouse = warehouse.orEmpty(),
        completedCount = completedCount,
        totalCount = totalCount
    )

    private fun MDPutawayDetail.toDomain(): MPutawayDetail = MPutawayDetail(
        orderNo = orderNo,
        inboundLineNo = inboundLineNo,
        lineNo = lineNo,
        status = status.toDetailStatus(),
        batchNo = batchNo,
        rfid = rfid,
        itemCode = itemCode,
        description = description,
        unit = unit,
        warehouse = warehouse
    )

    private fun String.toOrderStatus(): EPutawayOrderStatus =
        EPutawayOrderStatus.entries.firstOrNull { it.label == this }
            ?: throw NetworkException(PutawayApiError.INVALID_ORDER_STATUS)

    private fun String.toDetailStatus(): EPutawayDetailStatus =
        EPutawayDetailStatus.entries.firstOrNull { it.label == this }
            ?: throw NetworkException(PutawayApiError.INVALID_DETAIL_STATUS)
}
