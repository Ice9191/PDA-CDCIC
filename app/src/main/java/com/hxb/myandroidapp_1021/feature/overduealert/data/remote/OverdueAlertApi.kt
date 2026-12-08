package com.hxb.myandroidapp_1021.feature.overduealert.data.remote

import com.hxb.myandroidapp_1021.core.network.HttpClient.ApiResponse
import com.hxb.myandroidapp_1021.core.ui.common.PageResponseData
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.OverdueAlert
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * IF-005 告警查询接口。
 */
interface OverdueAlertApi {
    @POST("open/toolLib/alarm/query")
    @SkipCallbackExecutor
    fun queryAlarms(
        @Body request: AlarmQueryRequest
    ): Call<ApiResponse<PageResponseData<OverdueAlert>>>
}
