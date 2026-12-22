package com.hxb.myandroidapp_1021.feature.picking.domain.repository

import com.hxb.myandroidapp_1021.feature.picking.domain.enums.EPickingStatus
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingConfirmRequest
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingOrder
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingPage

interface PickingRepository {
    /**
     * 分页查询拣选单，支持关键词、状态、工班及计划日期筛选
     */
    suspend fun loadOrders(
        pageNo: Int,
        pageSize: Int,
        keyword: String,
        status: EPickingStatus?,
        workGroup: String?,
        beginDate: String,
        endDate: String
    ): MPickingPage<MPickingOrder>

    /**
     * 根据拣选单号查询扫描作业所需的单据及明细
     */
    suspend fun loadScanOrder(
        orderNo: String
    ): MPickingOrder

    /**
     * 根据原始 EPC 查询绑定的业务 RFID，未绑定时返回 null
     */
    suspend fun findRfidByEpc(
        epc: String
    ): String?

    /**
     * 提交本批次拣选结果并返回更新后的单据
     */
    suspend fun submitPicking(
        request: MPickingConfirmRequest
    ): MPickingOrder

    /**
     * 关闭指定拣选单并返回更新后的单据
     */
    suspend fun closeOrder(
        orderNo: String
    ): MPickingOrder

    /**
     * 根据关键词分页查询工班名称
     */
    suspend fun loadWorkGroups(
        keyword: String,
        pageNo: Int,
        pageSize: Int
    ): MPickingPage<String>
}
