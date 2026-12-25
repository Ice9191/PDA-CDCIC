package com.hxb.myandroidapp_1021.feature.serverconfig.data.remote

import com.hxb.myandroidapp_1021.core.network.annotation.ApiId
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.GET

interface ServerConfigApi {
    @ApiId("API-009")
    @GET("health")
    @SkipCallbackExecutor
    fun checkHealth(): Call<ApiResponse<Boolean>>
}
