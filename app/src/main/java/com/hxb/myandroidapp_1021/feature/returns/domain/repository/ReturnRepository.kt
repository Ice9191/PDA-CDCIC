package com.hxb.myandroidapp_1021.feature.returns.domain.repository

import com.hxb.myandroidapp_1021.feature.returns.domain.model.ReturnBatchConfirmRequest
import com.hxb.myandroidapp_1021.feature.returns.domain.model.ReturnConfirmRequest
import com.hxb.myandroidapp_1021.feature.returns.domain.model.ReturnOrder

/**
 * 归还上架模块的数据入口；Mock 与正式接口实现同一契约。
 * TODO: 字段未确定，分页、错误码和货位校验接口需与后端确认。
 */
interface ReturnRepository {
    suspend fun loadOrders(): List<ReturnOrder>

    suspend fun loadScanOrder(): ReturnOrder

    /**
     * 查询原始 EPC 绑定的业务 RFID 编码，供扫描页 RFID 核对使用。
     */
    suspend fun findRfidByEpc(epc: String): String?

    suspend fun submitPutaway(request: ReturnConfirmRequest): Boolean

    /**
     * 批量上架提交：将已读取的多条待上架明细统一上架到同一货位。
     * TODO: 字段未确定，正式批量上架接口契约需与后端确认。
     */
    suspend fun submitBatchPutaway(request: ReturnBatchConfirmRequest): Boolean
}
