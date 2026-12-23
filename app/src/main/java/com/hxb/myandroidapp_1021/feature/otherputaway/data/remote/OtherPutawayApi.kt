package com.hxb.myandroidapp_1021.feature.otherputaway.data.remote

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
    @POST("open/other-putaway/order/query")
    @SkipCallbackExecutor
    fun query(@Body request: MROtherPutawayQuery): Call<ApiResponse<PageResponseData<MDOtherPutawayOrder>>>

    @POST("open/other-putaway/order/detail/query")
    @SkipCallbackExecutor
    fun detail(@Body request: MROtherPutawayOrder): Call<ApiResponse<MDOtherPutawayOrder>>

    @POST("open/other-putaway/confirm")
    @SkipCallbackExecutor
    fun confirm(@Body request: MROtherPutawayConfirm): Call<ApiResponse<MDOtherPutawayOrder>>

    @POST("open/picking/rfid/query")
    @SkipCallbackExecutor
    fun queryRfid(@Body request: MROtherPutawayRfid): Call<ApiResponse<String>>
}
