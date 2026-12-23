package com.hxb.myandroidapp_1021.feature.tempborrow.data.remote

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
    @POST("open/temp-borrow/order/query")
    @SkipCallbackExecutor
    fun query(@Body request: MRTempBorrowQuery): Call<ApiResponse<PageResponseData<MDTempBorrowOrder>>>

    @POST("open/temp-borrow/order/detail/query")
    @SkipCallbackExecutor
    fun detail(@Body request: MRTempBorrowOrder): Call<ApiResponse<MDTempBorrowOrder>>

    @POST("open/temp-borrow/confirm")
    @SkipCallbackExecutor
    fun confirm(@Body request: MRTempBorrowConfirm): Call<ApiResponse<MDTempBorrowOrder>>

    @POST("open/temp-borrow/order/create")
    @SkipCallbackExecutor
    fun create(@Body request: MRTempBorrowCreate): Call<ApiResponse<MDTempBorrowOrder>>

    @GET("open/temp-borrow/order/options")
    @SkipCallbackExecutor
    fun options(): Call<ApiResponse<MDTempBorrowOptions>>
}
