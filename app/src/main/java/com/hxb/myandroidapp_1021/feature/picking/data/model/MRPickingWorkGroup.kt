package com.hxb.myandroidapp_1021.feature.picking.data.model

import kotlinx.serialization.Serializable

/**
 * 工班列表查询请求
 */
@Serializable
data class MRPickingWorkGroup(
    val keyword: String?,    // 工班名称关键词
    val pageNo: Int,         // 当前页码
    val pageSize: Int        // 每页数量
)