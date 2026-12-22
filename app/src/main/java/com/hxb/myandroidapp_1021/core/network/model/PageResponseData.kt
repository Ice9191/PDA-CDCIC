package com.hxb.myandroidapp_1021.core.network.model

import kotlinx.serialization.Serializable

/**
 * 通用分页接口响应 data 体，适用于包含 pageNo、pageSize、total 与 rows 的查询接口
 */
@Serializable
data class PageResponseData<T>(
    val pageNo: Int = 1,               // 当前页码
    val pageSize: Int = 20,            // 每页数量
    val total: Int = 0,                // 总记录数
    val rows: List<T> = emptyList()    // 当前页数据
)
