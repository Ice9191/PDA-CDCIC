package com.hxb.myandroidapp_1021.feature.stockdetail.data.remote

import com.hxb.myandroidapp_1021.core.network.annotation.ApiId
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.core.network.model.PageResponseData
import com.hxb.myandroidapp_1021.feature.stockdetail.data.model.MDStockDetail
import com.hxb.myandroidapp_1021.feature.stockdetail.data.model.MRStockDetailQualityUpdate
import com.hxb.myandroidapp_1021.feature.stockdetail.data.model.MRStockDetailQuery
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * IF-002 工器具库存明细查询接口
 */
interface StockDetailApi {
    @ApiId("API-033")
    @POST("open/toolLib/stock/query")
    @SkipCallbackExecutor
    fun queryStock(
        @Body request: MRStockDetailQuery
    ): Call<ApiResponse<PageResponseData<MDStockDetail>>>

    @ApiId("API-034")
    @POST("open/toolLib/stock/updateQuality")
    @SkipCallbackExecutor
    fun updateQuality(
        @Body request: MRStockDetailQualityUpdate
    ): Call<ApiResponse<MDStockDetail>>
}
