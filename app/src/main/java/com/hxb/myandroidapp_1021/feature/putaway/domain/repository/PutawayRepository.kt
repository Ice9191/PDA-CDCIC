package com.hxb.myandroidapp_1021.feature.putaway.domain.repository

import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayOrderStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayConfirmResult
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayDetail
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayOrderPage

interface PutawayRepository {
    /**
     * 按页查询上架单列表
     */
    suspend fun loadPage(
        pageNo: Int,
        pageSize: Int,
        keyword: String = "",
        status: EPutawayOrderStatus? = null
    ): MPutawayOrderPage

    /**
     * 按上架单号拉取明细列表
     */
    suspend fun loadOrderDetails(orderNo: String): List<MPutawayDetail>

    // 确认同一单据、同一货位的本批明细
    suspend fun confirmPutaway(
        orderNo: String,
        location: String,
        details: List<MPutawayDetail>
    ): List<MPutawayConfirmResult>
}
