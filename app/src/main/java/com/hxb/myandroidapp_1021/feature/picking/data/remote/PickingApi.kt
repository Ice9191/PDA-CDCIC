package com.hxb.myandroidapp_1021.feature.picking.data.remote

import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.core.network.model.PageResponseData
import com.hxb.myandroidapp_1021.feature.picking.data.model.MDPickingOrder
import com.hxb.myandroidapp_1021.feature.picking.data.model.MDPickingWorkGroup
import com.hxb.myandroidapp_1021.feature.picking.data.model.MRPickingConfirm
import com.hxb.myandroidapp_1021.feature.picking.data.model.MRPickingOrder
import com.hxb.myandroidapp_1021.feature.picking.data.model.MRPickingQuery
import com.hxb.myandroidapp_1021.feature.picking.data.model.MRPickingRfid
import com.hxb.myandroidapp_1021.feature.picking.data.model.MRPickingWorkGroup
import retrofit2.Call
import retrofit2.SkipCallbackExecutor
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * 拣选业务网络接口
 */
interface PickingApi {
    /**
     * 分页查询拣选单
     */
    @POST("open/picking/order/query")
    @SkipCallbackExecutor
    fun queryOrders(
        @Body request: MRPickingQuery
    ): Call<ApiResponse<PageResponseData<MDPickingOrder>>>

    /**
     * 根据拣选单号查询单据详情
     */
    @POST("open/picking/order/detail/query")
    @SkipCallbackExecutor
    fun queryOrderDetail(
        @Body request: MRPickingOrder
    ): Call<ApiResponse<MDPickingOrder>>

    /**
     * 提交本批次拣选结果
     */
    @POST("open/picking/confirm")
    @SkipCallbackExecutor
    fun confirmPicking(
        @Body request: MRPickingConfirm
    ): Call<ApiResponse<MDPickingOrder>>

    /**
     * 关闭指定拣选单
     */
    @POST("open/picking/order/close")
    @SkipCallbackExecutor
    fun closeOrder(
        @Body request: MRPickingOrder
    ): Call<ApiResponse<MDPickingOrder>>

    /**
     * 根据 EPC 查询 RFID 编码
     */
    @POST("open/picking/rfid/query")
    @SkipCallbackExecutor
    fun queryRfidByEpc(
        @Body request: MRPickingRfid
    ): Call<ApiResponse<String>>

    /**
     * 分页查询工班列表
     */
    @POST("open/picking/work-group/query")
    @SkipCallbackExecutor
    fun queryWorkGroups(
        @Body request: MRPickingWorkGroup
    ): Call<ApiResponse<PageResponseData<MDPickingWorkGroup>>>
}