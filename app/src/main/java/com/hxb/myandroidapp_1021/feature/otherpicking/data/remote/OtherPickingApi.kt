package com.hxb.myandroidapp_1021.feature.otherpicking.data.remote

import com.hxb.myandroidapp_1021.core.network.annotation.ApiId
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.core.network.model.PageResponseData
import com.hxb.myandroidapp_1021.feature.otherpicking.data.model.MDOtherPickingOrder
import com.hxb.myandroidapp_1021.feature.otherpicking.data.model.MROtherPickingConfirm
import com.hxb.myandroidapp_1021.feature.otherpicking.data.model.MROtherPickingOrder
import com.hxb.myandroidapp_1021.feature.otherpicking.data.model.MROtherPickingQuery
import com.hxb.myandroidapp_1021.feature.otherpicking.data.model.MROtherPickingRfid
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

interface OtherPickingApi {
    @ApiId("API-010")
    @POST("open/other-picking/order/query")
    @SkipCallbackExecutor
    fun query(@Body request: MROtherPickingQuery): Call<ApiResponse<PageResponseData<MDOtherPickingOrder>>>

    @ApiId("API-011")
    @POST("open/other-picking/order/detail/query")
    @SkipCallbackExecutor
    fun detail(@Body request: MROtherPickingOrder): Call<ApiResponse<MDOtherPickingOrder>>

    @ApiId("API-012")
    @POST("open/other-picking/confirm")
    @SkipCallbackExecutor
    fun confirm(@Body request: MROtherPickingConfirm): Call<ApiResponse<MDOtherPickingOrder>>

    @ApiId("API-013")
    @POST("open/picking/rfid/query")
    @SkipCallbackExecutor
    fun queryRfid(@Body request: MROtherPickingRfid): Call<ApiResponse<String>>
}
