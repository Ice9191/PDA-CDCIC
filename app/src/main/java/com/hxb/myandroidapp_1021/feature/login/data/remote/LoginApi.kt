package com.hxb.myandroidapp_1021.feature.login.data.remote

import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.feature.login.data.model.MDLoginResponse
import com.hxb.myandroidapp_1021.feature.login.data.model.MRLoginRequest
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

interface LoginApi {
    @POST("login")
    @SkipCallbackExecutor
    fun login(
        @Body request: MRLoginRequest
    ): Call<ApiResponse<MDLoginResponse>>
}
