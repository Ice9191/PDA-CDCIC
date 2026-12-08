package com.hxb.myandroidapp_1021.feature.stockdetail.data.remote

import com.hxb.myandroidapp_1021.core.network.HttpClient.ApiResponse
import com.hxb.myandroidapp_1021.core.ui.common.PageResponseData
import com.hxb.myandroidapp_1021.feature.stockdetail.domain.model.StockDetail
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * IF-002 工器具库存明细查询接口。
 */
interface StockDetailApi {
    @POST("open/toolLib/stock/query")
    @SkipCallbackExecutor
    fun queryStock(
        @Body request: StockQueryRequest
    ): Call<ApiResponse<PageResponseData<StockDetail>>>
}
