package com.hxb.myandroidapp_1021.feature.stockdetail.domain.repository

import com.hxb.myandroidapp_1021.feature.stockdetail.domain.enums.EStockDetailQualityStatus
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.enums.EStockDetailStatus
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.MStockDetail
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.MStockDetailPage

/**
 * 库存明细查询入口，对应《工器具库对接-接口文档》IF-002 工器具库存明细查询
 */
interface StockDetailRepository {
    /**
     * 按页与查询条件调用工器具库存明细查询接口
     */
    suspend fun loadPage(
        pageNo: Int,
        pageSize: Int,
        stockStatus: EStockDetailStatus?,
        warehouseName: String
    ): MStockDetailPage

    suspend fun updateQuality(
        rfidCode: String,
        qualityStatus: EStockDetailQualityStatus
    ): MStockDetail
}
