package com.hxb.myandroidapp_1021.feature.putaway.domain.repository

import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayDetail
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayLocation
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayOrderPage
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayOrderStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.PutawayRequest

interface PutawayRepository {
    /**
     * 按页查询上架单列表。
     */
    suspend fun loadPage(
        pageNo: Int,
        pageSize: Int,
        keyword: String = "",
        status: PutawayOrderStatus? = null
    ): PutawayOrderPage

    /**
     * 按上架单号拉取明细列表。
     */
    suspend fun loadOrderDetails(orderNo: String): List<PutawayDetail>

    /**
     * 返回当前上架操作人。
     */
    suspend fun loadOperator(): String

    /**
     * 按货位码查询货位；不存在时返回 null。
     */
    suspend fun validateLocation(code: String): PutawayLocation?

    /**
     * 查询原始 EPC 绑定的业务 RFID 编码。
     */
    suspend fun findRfidByEpc(epc: String): String?

    /**
     * 提交单件上架，返回是否成功。
     */
    suspend fun confirmPutaway(request: PutawayRequest): Boolean
}
