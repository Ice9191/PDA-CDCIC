package com.hxb.myandroidapp_1021.feature.tempborrow.data.remote

import com.hxb.myandroidapp_1021.core.network.annotation.ApiId
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.core.network.model.PageResponseData
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MDTempBorrowOptions
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MDTempBorrowOrder
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MRTempBorrowConfirm
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MRTempBorrowCreate
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MRTempBorrowOrder
import com.hxb.myandroidapp_1021.feature.tempborrow.data.model.MRTempBorrowQuery
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface TempBorrowApi {
    @ApiId("API-025")
    @POST("open/temp-borrow/order/query")
    @SkipCallbackExecutor
    fun query(@Body request: MRTempBorrowQuery): Call<ApiResponse<PageResponseData<MDTempBorrowOrder>>>

    @ApiId("API-026")
    @POST("open/temp-borrow/order/detail/query")
    @SkipCallbackExecutor
    fun detail(@Body request: MRTempBorrowOrder): Call<ApiResponse<MDTempBorrowOrder>>

    @ApiId("API-027")
    @POST("open/temp-borrow/confirm")
    @SkipCallbackExecutor
    fun confirm(@Body request: MRTempBorrowConfirm): Call<ApiResponse<MDTempBorrowOrder>>

    @ApiId("API-028")
    @POST("open/temp-borrow/order/create")
    @SkipCallbackExecutor
    fun create(@Body request: MRTempBorrowCreate): Call<ApiResponse<MDTempBorrowOrder>>

    @ApiId("API-029")
    @GET("open/temp-borrow/order/options")
    @SkipCallbackExecutor
    fun options(): Call<ApiResponse<MDTempBorrowOptions>>
}
