package com.hxb.myandroidapp_1021.feature.otherputaway.data.remote

import com.hxb.myandroidapp_1021.core.network.annotation.ApiId
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.core.network.model.PageResponseData
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MDOtherPutawayOrder
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MROtherPutawayConfirm
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MROtherPutawayOrder
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MROtherPutawayQuery
import com.hxb.myandroidapp_1021.feature.otherputaway.data.model.MROtherPutawayRfid
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

interface OtherPutawayApi {
    @ApiId("API-017")
    @POST("open/other-putaway/order/query")
    @SkipCallbackExecutor
    fun query(@Body request: MROtherPutawayQuery): Call<ApiResponse<PageResponseData<MDOtherPutawayOrder>>>

    @ApiId("API-018")
    @POST("open/other-putaway/order/detail/query")
    @SkipCallbackExecutor
    fun detail(@Body request: MROtherPutawayOrder): Call<ApiResponse<MDOtherPutawayOrder>>

    @ApiId("API-019")
    @POST("open/other-putaway/confirm")
    @SkipCallbackExecutor
    fun confirm(@Body request: MROtherPutawayConfirm): Call<ApiResponse<MDOtherPutawayOrder>>

    @ApiId("API-020")
    @POST("open/picking/rfid/query")
    @SkipCallbackExecutor
    fun queryRfid(@Body request: MROtherPutawayRfid): Call<ApiResponse<String>>
}
