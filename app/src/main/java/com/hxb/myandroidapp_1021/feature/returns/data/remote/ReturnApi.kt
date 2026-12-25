package com.hxb.myandroidapp_1021.feature.returns.data.remote

import com.hxb.myandroidapp_1021.core.network.annotation.ApiId
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.core.network.model.PageResponseData
import com.hxb.myandroidapp_1021.feature.returns.data.model.MDReturnOrder
import com.hxb.myandroidapp_1021.feature.returns.data.model.MRReturnConfirm
import com.hxb.myandroidapp_1021.feature.returns.data.model.MRReturnOrder
import com.hxb.myandroidapp_1021.feature.returns.data.model.MRReturnQuery
import com.hxb.myandroidapp_1021.feature.returns.data.model.MRReturnRfid
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

interface ReturnApi {
    @ApiId("API-021")
    @POST("open/return/order/query")
    @SkipCallbackExecutor
    fun query(@Body request: MRReturnQuery): Call<ApiResponse<PageResponseData<MDReturnOrder>>>

    @ApiId("API-022")
    @POST("open/return/order/detail/query")
    @SkipCallbackExecutor
    fun detail(@Body request: MRReturnOrder): Call<ApiResponse<MDReturnOrder>>

    @ApiId("API-023")
    @POST("open/return/confirm")
    @SkipCallbackExecutor
    fun confirm(@Body request: MRReturnConfirm): Call<ApiResponse<MDReturnOrder>>

    @ApiId("API-024")
    @POST("open/picking/rfid/query")
    @SkipCallbackExecutor
    fun queryRfid(@Body request: MRReturnRfid): Call<ApiResponse<String>>
}
