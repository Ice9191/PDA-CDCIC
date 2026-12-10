package com.hxb.myandroidapp_1021.feature.otherputaway.domain.repository

import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.OtherPutawayBatchConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.OtherPutawayConfirmRequest
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.OtherPutawayOrder

/**
 * 其他上架数据来源；页面只依赖本接口，模拟实现位于 data 层。
 */
interface OtherPutawayRepository {

    /**
     * 查询其他上架任务及明细。
     * TODO: 字段未确定：查询条件、分页方式和接口字段名待与后端确认。
     */
    suspend fun loadOrders(): List<OtherPutawayOrder>

    /**
     * 查询原始 EPC 绑定的业务 RFID 编码，供扫描页 RFID 核对使用。
     */
    suspend fun findRfidByEpc(epc: String): String?

    /**
     * 提交单件上架确认；返回 true 表示提交成功。
     * TODO: 字段未确定：提交接口的字段名与返回结构待与后端确认。
     */
    suspend fun submitPutaway(request: OtherPutawayConfirmRequest): Boolean

    /**
     * 提交批量上架确认；返回 true 表示提交成功。
     * TODO: 字段未确定：批量上架接口的字段名与返回结构待与后端确认。
     */
    suspend fun submitBatchPutaway(request: OtherPutawayBatchConfirmRequest): Boolean
}
