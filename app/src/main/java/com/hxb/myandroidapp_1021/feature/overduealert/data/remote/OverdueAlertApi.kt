package com.hxb.myandroidapp_1021.feature.overduealert.data.remote

import com.hxb.myandroidapp_1021.core.network.annotation.ApiId
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.core.network.model.PageResponseData
import com.hxb.myandroidapp_1021.feature.overduealert.data.model.MDOverdueAlert
import com.hxb.myandroidapp_1021.feature.overduealert.data.model.MROverdueAlertQuery
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * IF-005 告警查询接口
 */
interface OverdueAlertApi {
    @ApiId("API-035")
    @POST("open/toolLib/alarm/query")
    @SkipCallbackExecutor
    fun queryAlarms(
        @Body request: MROverdueAlertQuery
    ): Call<ApiResponse<PageResponseData<MDOverdueAlert>>>
}
