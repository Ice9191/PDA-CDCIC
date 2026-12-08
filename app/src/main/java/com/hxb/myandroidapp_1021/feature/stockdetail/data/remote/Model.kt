package com.hxb.myandroidapp_1021.feature.stockdetail.data.remote

import kotlinx.serialization.Serializable

/**
 * POST /open/toolLib/stock/query 请求体；无值字段保持 null 省略，不传空字符串。
 */
@Serializable
data class StockQueryRequest(
    val rfidCode: String? = null,
    val materialCode: String? = null,
    val stockStatus: String? = null,
    val warehouseName: String? = null,
    val pageNo: Int? = null,
    val pageSize: Int? = null
)
