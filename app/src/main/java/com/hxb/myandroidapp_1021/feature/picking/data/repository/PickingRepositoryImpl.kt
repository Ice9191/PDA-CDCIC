package com.hxb.myandroidapp_1021.feature.picking.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.picking.data.model.MDPickingDetail
import com.hxb.myandroidapp_1021.feature.picking.data.model.MDPickingOrder
import com.hxb.myandroidapp_1021.feature.picking.data.model.MRPickingConfirm
import com.hxb.myandroidapp_1021.feature.picking.data.model.MRPickingOrder
import com.hxb.myandroidapp_1021.feature.picking.data.model.MRPickingQuery
import com.hxb.myandroidapp_1021.feature.picking.data.model.MRPickingRfid
import com.hxb.myandroidapp_1021.feature.picking.data.model.MRPickingWorkGroup
import com.hxb.myandroidapp_1021.feature.picking.data.remote.PickingApi
import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingDetailStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingConfirmRequest
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingDetail
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingOrder
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingPage
import com.hxb.myandroidapp_1021.feature.picking.domain.repository.PickingRepository
import com.hxb.myandroidapp_1021.feedback.business.picking.PickingApiError
import javax.inject.Inject

class PickingRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : PickingRepository {
    override suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: EPickingStatus?,
        workGroup: String?,
        beginDate: String,
        endDate: String
    ): MPickingPage<MPickingOrder> {
        val request = MRPickingQuery(
            keyword = keyword.trim().takeIf { it.isNotEmpty() },
            status = status?.name,
            workGroup = workGroup?.takeIf { it.isNotBlank() },
            beginDate = beginDate.takeIf { it.isNotBlank() },
            endDate = endDate.takeIf { it.isNotBlank() },
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(PickingApi::class.java)
        val res = httpClient.request(
            api.queryOrders(request),
            expectedStatus = 200
        ) ?: throw NetworkException(PickingApiError.ORDER_LIST_DATA_NULL)
        return MPickingPage(
            records = res.rows.map { order -> order.toDomain() },
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }

    override suspend fun loadScanOrder(
        orderNo: String
    ): MPickingOrder {
        val request = MRPickingOrder(
            orderNo = orderNo
        )
        val api = httpClient.retrofit.create(PickingApi::class.java)
        val res = httpClient.request(
            api.queryOrderDetail(request),
            expectedStatus = 200
        ) ?: throw NetworkException(PickingApiError.ORDER_DETAIL_DATA_NULL)
        val order = res.toDomain()
        if (order.orderNo != orderNo) throw NetworkException(PickingApiError.ORDER_NO_MISMATCH)
        return order
    }

    override suspend fun findRfidByEpc(
        epc: String
    ): String? {
        val request = MRPickingRfid(
            epc = epc
        )
        val api = httpClient.retrofit.create(PickingApi::class.java)
        val res = httpClient.request(
            api.queryRfidByEpc(request),
            expectedStatus = 200
        )
        return res
    }

    override suspend fun submitPicking(
        request: MPickingConfirmRequest
    ): MPickingOrder {
        val body = MRPickingConfirm(
            orderNo = request.orderNo,
            rfids = request.rfids
        )
        val api = httpClient.retrofit.create(PickingApi::class.java)
        val res = httpClient.request(
            api.confirmPicking(body),
            expectedStatus = 200
        ) ?: throw NetworkException(PickingApiError.SUBMIT_DATA_NULL)
        return res.toDomain()
    }

    override suspend fun closeOrder(
        orderNo: String
    ): MPickingOrder {
        val request = MRPickingOrder(
            orderNo = orderNo
        )
        val api = httpClient.retrofit.create(PickingApi::class.java)
        val res = httpClient.request(
            api.closeOrder(request),
            expectedStatus = 200
        ) ?: throw NetworkException(PickingApiError.CLOSE_ORDER_DATA_NULL)
        return res.toDomain()
    }

    override suspend fun loadWorkGroups(
        keyword: String,
        pageNo: Int,
        pageSize: Int
    ): MPickingPage<String> {
        // 创建请求模型
        val request = MRPickingWorkGroup(
            keyword = keyword.trim().takeIf { it.isNotEmpty() },
            pageNo = pageNo,
            pageSize = pageSize
        )
        // 创建 Retrofit 接口
        val api = httpClient.retrofit.create(PickingApi::class.java)
        // 发起网络请求并校验响应
        val res = httpClient.request(
            api.queryWorkGroups(request),
            expectedStatus = 200
        ) ?: throw NetworkException(PickingApiError.WORK_GROUP_DATA_NULL)
        // 转换并返回业务数据
        return MPickingPage(
            records = res.rows.map { workGroup -> workGroup.name },
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )

    }

    /**
     * 将拣选单响应及嵌套明细转换为业务模型
     */
    private fun MDPickingOrder.toDomain(): MPickingOrder {
        val orderStatus = EPickingStatus.entries.firstOrNull {
            it.name == status
        } ?: throw NetworkException(PickingApiError.INVALID_ORDER_STATUS)

        return MPickingOrder(
            borrowOrderNo = borrowOrderNo,
            orderNo = orderNo,
            workshop = workshop,
            workGroup = workGroup,
            borrower = borrower,
            plannedDate = plannedDate,
            createdBy = createdBy,
            createdAt = createdAt,
            updatedBy = updatedBy,
            updatedAt = updatedAt,
            status = orderStatus,
            details = details.map { detail -> detail.toDomain() }
        )
    }

    /**
     * 将拣选明细响应转换为业务模型
     */
    private fun MDPickingDetail.toDomain(): MPickingDetail {
        val detailStatus = EPickingDetailStatus.entries.firstOrNull {
            it.name == status
        } ?: throw NetworkException(PickingApiError.INVALID_DETAIL_STATUS)

        return MPickingDetail(
            orderNo = orderNo,
            lineNo = lineNo,
            rfid = rfid,
            itemCode = itemCode,
            description = description,
            unit = unit,
            batchNo = batchNo,
            warehouse = warehouse,
            location = location,
            createdBy = createdBy,
            createdAt = createdAt,
            updatedBy = updatedBy,
            updatedAt = updatedAt,
            status = detailStatus
        )
    }
}