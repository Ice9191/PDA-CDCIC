package com.hxb.myandroidapp_1021.feature.putaway.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.HttpClient.NetworkError
import com.hxb.myandroidapp_1021.core.network.HttpClient.NetworkException
import com.hxb.myandroidapp_1021.feature.dashboard.data.remote.DashboardApi
import com.hxb.myandroidapp_1021.feature.putaway.data.remote.PutawayApi
import com.hxb.myandroidapp_1021.feature.putaway.data.remote.PutawayDetailDto
import com.hxb.myandroidapp_1021.feature.putaway.data.remote.PutawayDetailQueryRequest
import com.hxb.myandroidapp_1021.feature.putaway.data.remote.PutawayOrderDto
import com.hxb.myandroidapp_1021.feature.putaway.data.remote.PutawayQueryRequest
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayDetail
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayDetailStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayLocation
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayOrder
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayOrderPage
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayOrderStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayRequest
import com.hxb.myandroidapp_1021.feature.putaway.domain.repository.PutawayRepository
import javax.inject.Inject

private const val DETAIL_PAGE_SIZE = 100

/**
 * 上架单网络数据源：列表与明细查询接正式接口，操作人复用用户信息接口，其余未定稿接口待后端确认后接入。
 */
class PutawayRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : PutawayRepository {
    override suspend fun loadPage(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: PutawayOrderStatus?
    ): PutawayOrderPage {
        val request = PutawayQueryRequest(
            keyword = keyword.trim().takeIf { it.isNotEmpty() },
            status = status?.label,
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(PutawayApi::class.java)
        val res = httpClient.request(api.queryOrders(request), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        return PutawayOrderPage(
            records = res.rows.map { it.toDomain() },
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }

    override suspend fun loadOrderDetails(orderNo: String): List<PutawayDetail> {
        val api = httpClient.retrofit.create(PutawayApi::class.java)
        val collected = mutableListOf<PutawayDetail>()
        var pageNo = 1
        while (true) {
            val request = PutawayDetailQueryRequest(
                orderNo = orderNo,
                pageNo = pageNo,
                pageSize = DETAIL_PAGE_SIZE
            )
            val res = httpClient.request(api.queryDetails(request), expectedStatus = 200)
                ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
            val rows = res.rows.map { it.toDomain() }
            collected += rows
            if (collected.size >= res.total || rows.isEmpty()) break
            pageNo += 1
        }
        return collected
    }

    override suspend fun loadOperator(): String {
        val api = httpClient.retrofit.create(DashboardApi::class.java)
        val res = httpClient.request(api.getUserInfo(), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        return res.userName
    }

    // TODO: 字段未确定：货位校验、EPC 映射及上架确认提交接口待与后端定稿后接入真实请求。
    override suspend fun validateLocation(code: String): PutawayLocation? = null

    override suspend fun findRfidByEpc(epc: String): String? = null

    override suspend fun confirmPutaway(request: PutawayRequest): Boolean {
        throw IllegalStateException("上架确认提交接口尚未接入")
    }

    private fun PutawayOrderDto.toDomain(): PutawayOrder = PutawayOrder(
        inboundOrderNo = inboundOrderNo,
        orderNo = orderNo,
        status = status.toOrderStatus(),
        operator = operator.orEmpty(),
        putawayTime = putawayTime.orEmpty(),
        warehouse = warehouse.orEmpty(),
        completedCount = completedCount,
        totalCount = totalCount
    )

    private fun PutawayDetailDto.toDomain(): PutawayDetail = PutawayDetail(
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

    private fun String.toOrderStatus(): PutawayOrderStatus =
        PutawayOrderStatus.entries.firstOrNull { it.label == this }
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)

    private fun String.toDetailStatus(): PutawayDetailStatus =
        PutawayDetailStatus.entries.firstOrNull { it.label == this }
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
}
