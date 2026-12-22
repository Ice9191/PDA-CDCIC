package com.hxb.myandroidapp_1021.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val code: Int,                  // 业务状态码
    val message: String? = null,    // 响应消息
    val data: T? = null             // 业务数据
)
