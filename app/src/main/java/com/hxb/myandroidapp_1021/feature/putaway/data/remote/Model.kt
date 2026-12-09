package com.hxb.myandroidapp_1021.feature.putaway.data.remote

import kotlinx.serialization.Serializable

/**
 * POST /open/toolLib/putaway/query 请求体；无值字段保持 null 省略，不传空字符串。
 */
@Serializable
data class PutawayQueryRequest(
    val keyword: String? = null,
    val status: String? = null,
    val pageNo: Int? = null,
    val pageSize: Int? = null
)

/**
 * POST /open/toolLib/putaway/detail/query 请求体。
 */
@Serializable
data class PutawayDetailQueryRequest(
    val orderNo: String,
    val pageNo: Int? = null,
    val pageSize: Int? = null
)

/**
 * 上架单分页列表响应条目，路径与字段按约定预设，正式联调前与后端最终核对。
 */
@Serializable
data class PutawayOrderDto(
    val inboundOrderNo: String,
    val orderNo: String,
    val status: String,
    val operator: String? = null,
    val putawayTime: String? = null,
    val warehouse: String? = null,
    val completedCount: Int = 0,
    val totalCount: Int = 0
)

/**
 * 上架单明细响应条目。
 */
@Serializable
data class PutawayDetailDto(
    val orderNo: String,
    val inboundLineNo: String,
    val lineNo: String,
    val status: String,
    val batchNo: String,
    val rfid: String,
    val itemCode: String,
    val description: String,
    val unit: String,
    val warehouse: String
)
