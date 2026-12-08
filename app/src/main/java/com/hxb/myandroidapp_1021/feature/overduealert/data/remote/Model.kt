package com.hxb.myandroidapp_1021.feature.overduealert.data.remote

import kotlinx.serialization.Serializable

/**
 * POST /open/toolLib/alarm/query 请求体；无值字段保持 null 省略，不传空字符串。
 * alarmType 不设默认值，确保默认 Json 配置下始终序列化“超期未还”并忽略门禁异常。
 */
@Serializable
data class AlarmQueryRequest(
    val alarmType: String,
    val handleStatus: String? = null,
    val beginTime: String? = null,
    val endTime: String? = null,
    val pageNo: Int? = null,
    val pageSize: Int? = null
)
