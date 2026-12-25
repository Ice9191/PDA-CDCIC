package com.hxb.myandroidapp_1021.feature.dashboard.data.remote

import com.hxb.myandroidapp_1021.core.network.annotation.ApiId
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.feature.dashboard.data.model.MDDashboardUser
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.GET

interface DashboardApi {
    @ApiId("API-008")
    @GET("user-info")
    @SkipCallbackExecutor
    fun getUserInfo(): Call<ApiResponse<MDDashboardUser>>
}
