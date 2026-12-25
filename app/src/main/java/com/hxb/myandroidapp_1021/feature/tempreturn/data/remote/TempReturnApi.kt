package com.hxb.myandroidapp_1021.feature.tempreturn.data.remote

import com.hxb.myandroidapp_1021.core.network.annotation.ApiId
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.core.network.model.PageResponseData
import com.hxb.myandroidapp_1021.feature.tempreturn.data.model.MDTempReturnOrder
import com.hxb.myandroidapp_1021.feature.tempreturn.data.model.MRTempReturnConfirm
import com.hxb.myandroidapp_1021.feature.tempreturn.data.model.MRTempReturnOrder
import com.hxb.myandroidapp_1021.feature.tempreturn.data.model.MRTempReturnQuery
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

interface TempReturnApi {
    @ApiId("API-030")
    @POST("open/temp-return/order/query")
    @SkipCallbackExecutor
    fun query(@Body request: MRTempReturnQuery): Call<ApiResponse<PageResponseData<MDTempReturnOrder>>>

    @ApiId("API-031")
    @POST("open/temp-return/order/detail/query")
    @SkipCallbackExecutor
    fun detail(@Body request: MRTempReturnOrder): Call<ApiResponse<MDTempReturnOrder>>

    @ApiId("API-032")
    @POST("open/temp-return/confirm")
    @SkipCallbackExecutor
    fun confirm(@Body request: MRTempReturnConfirm): Call<ApiResponse<MDTempReturnOrder>>
}
