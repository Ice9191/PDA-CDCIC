package com.hxb.myandroidapp_1021.feature.stockdetail.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.stockdetail.data.model.MDStockDetail
import com.hxb.myandroidapp_1021.feature.stockdetail.data.model.MRStockDetailQualityUpdate
import com.hxb.myandroidapp_1021.feature.stockdetail.data.model.MRStockDetailQuery
import com.hxb.myandroidapp_1021.feature.stockdetail.data.remote.StockDetailApi
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.enums.EStockDetailQualityStatus
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.enums.EStockDetailStatus
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.MStockDetail
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.MStockDetailPage
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.repository.StockDetailRepository
import com.hxb.myandroidapp_1021.feedback.business.stockdetail.StockDetailApiError
import javax.inject.Inject

/**
 * 工器具库存明细网络数据源，按 IF-002 接口查询分页数据
 */
class StockDetailRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : StockDetailRepository {
    override suspend fun loadPage(
        pageNo: Int,
        pageSize: Int,
        stockStatus: EStockDetailStatus?,
        warehouseName: String
    ): MStockDetailPage {
        val request = MRStockDetailQuery(
            stockStatus = stockStatus?.label,
            warehouseName = warehouseName.trim().takeIf { it.isNotEmpty() },
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(StockDetailApi::class.java)
        val res = httpClient.request(api.queryStock(request), expectedStatus = 200)
            ?: throw NetworkException(StockDetailApiError.STOCK_LIST_DATA_NULL)
        return MStockDetailPage(
            records = res.rows.map { it.toDomain() },
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }

    override suspend fun updateQuality(
        rfidCode: String,
        qualityStatus: EStockDetailQualityStatus
    ): MStockDetail {
        val request = MRStockDetailQualityUpdate(
            rfidCode = rfidCode,
            qualityStatus = qualityStatus.label
        )
        val api = httpClient.retrofit.create(StockDetailApi::class.java)
        val res = httpClient.request(api.updateQuality(request), expectedStatus = 200) {
            if (it == null || it.rfidCode != rfidCode || it.qualityStatus != qualityStatus.label) {
                throw NetworkException(StockDetailApiError.INVALID_QUALITY_RESULT)
            }
        } ?: throw NetworkException(StockDetailApiError.QUALITY_RESULT_NULL)
        return res.toDomain()
    }

    private fun MDStockDetail.toDomain() = MStockDetail(
        rfidCode = rfidCode,
        materialCode = materialCode,
        materialDesc = materialDesc,
        unit = unit,
        category = category,
        stockStatus = stockStatus,
        qualityStatus = qualityStatus,
        faultDesc = faultDesc,
        warehouseName = warehouseName,
        locator = locator,
        needCheck = needCheck,
        checkCycle = checkCycle,
        nextCheckDate = nextCheckDate,
        lastStocktakeTime = lastStocktakeTime,
        lastUpdateTime = lastUpdateTime
    )
}
