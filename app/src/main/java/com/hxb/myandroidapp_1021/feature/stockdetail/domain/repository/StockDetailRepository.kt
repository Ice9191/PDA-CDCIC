package com.hxb.myandroidapp_1021.feature.stockdetail.domain.repository

import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockDetailFilterState
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockDetailPage

/**
 * 库存明细查询入口，对应《工器具库对接-接口文档》IF-002 工器具库存明细查询。
 */
interface StockDetailRepository {
    /**
     * 按页与查询条件调用工器具库存明细查询接口。
     */
    suspend fun loadPage(
        pageNo: Int,
        pageSize: Int,
        searchQuery: String = "",
        filter: StockDetailFilterState = StockDetailFilterState()
    ): StockDetailPage
}
