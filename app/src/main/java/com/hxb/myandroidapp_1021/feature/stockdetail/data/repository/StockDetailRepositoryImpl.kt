package com.hxb.myandroidapp_1021.feature.stockdetail.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.HttpClient.NetworkError
import com.hxb.myandroidapp_1021.core.network.HttpClient.NetworkException
import com.hxb.myandroidapp_1021.feature.stockdetail.data.remote.StockDetailApi
import com.hxb.myandroidapp_1021.feature.stockdetail.data.remote.StockQueryRequest
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockDetailFilterState
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockDetailPage
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.repository.StockDetailRepository
import javax.inject.Inject

/**
 * 工器具库存明细网络数据源，按 IF-002 接口查询分页数据。
 */
class StockDetailRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : StockDetailRepository {
    override suspend fun loadPage(
        pageNo: Int,
        pageSize: Int,
        searchQuery: String,
        filter: StockDetailFilterState
    ): StockDetailPage {
        val trimmedQuery = searchQuery.trim().takeIf { it.isNotEmpty() }
        // 物资编码为纯数字（12位），含字母或连字符的输入按 RFID 编码检索。
        val materialCode = trimmedQuery?.takeIf { it.all(Char::isDigit) }
        val rfidCode = if (materialCode == null) trimmedQuery else null
        val request = StockQueryRequest(
            rfidCode = rfidCode,
            materialCode = materialCode,
            stockStatus = filter.stockStatus?.label,
            warehouseName = filter.warehouseName.trim().takeIf { it.isNotEmpty() },
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(StockDetailApi::class.java)
        val res = httpClient.request(api.queryStock(request), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        return StockDetailPage(
            records = res.rows,
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }
}
