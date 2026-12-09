package com.hxb.myandroidapp_1021.feature.putaway.data.remote

import com.hxb.myandroidapp_1021.core.network.HttpClient.ApiResponse
import com.hxb.myandroidapp_1021.core.ui.common.PageResponseData
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * 上架单列表与明细查询接口；按列表+明细拆分方案定义。
 */
interface PutawayApi {
    @POST("open/toolLib/putaway/query")
    @SkipCallbackExecutor
    fun queryOrders(
        @Body request: PutawayQueryRequest
    ): Call<ApiResponse<PageResponseData<PutawayOrderDto>>>

    @POST("open/toolLib/putaway/detail/query")
    @SkipCallbackExecutor
    fun queryDetails(
        @Body request: PutawayDetailQueryRequest
    ): Call<ApiResponse<PageResponseData<PutawayDetailDto>>>
}
