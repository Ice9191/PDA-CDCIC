package com.hxb.myandroidapp_1021.feature.picking.data.model

import kotlinx.serialization.Serializable

/**
 * 拣选单列表查询请求
 */
@Serializable
data class MRPickingQuery(
    val keyword: String?,       // 搜索关键词
    val status: String?,        // 拣选单状态
    val workGroup: String?,     // 工班
    val beginDate: String?,     // 计划开始日期
    val endDate: String?,       // 计划结束日期
    val pageNo: Int,            // 当前页码
    val pageSize: Int           // 每页数量
)