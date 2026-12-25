package com.hxb.myandroidapp_1021.feature.putaway.data.remote

import com.hxb.myandroidapp_1021.core.network.annotation.ApiId
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.core.network.model.PageResponseData
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MDPutawayConfirm
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MDPutawayDetail
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MDPutawayOrder
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MRPutawayConfirm
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MRPutawayDetailQuery
import com.hxb.myandroidapp_1021.feature.putaway.data.model.MRPutawayQuery
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * 上架单查询与批量确认接口
 */
interface PutawayApi {
    @ApiId("API-014")
    @POST("open/toolLib/putaway/query")
    @SkipCallbackExecutor
    fun queryOrders(
        @Body request: MRPutawayQuery
    ): Call<ApiResponse<PageResponseData<MDPutawayOrder>>>

    @ApiId("API-015")
    @POST("open/toolLib/putaway/detail/query")
    @SkipCallbackExecutor
    fun queryDetails(
        @Body request: MRPutawayDetailQuery
    ): Call<ApiResponse<PageResponseData<MDPutawayDetail>>>

    @ApiId("API-016")
    @POST("open/toolLib/putaway/confirm")
    @SkipCallbackExecutor
    fun confirmPutaway(
        @Body request: MRPutawayConfirm
    ): Call<ApiResponse<MDPutawayConfirm>>
}
