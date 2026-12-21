package com.hxb.myandroidapp_1021.feature.picking.domain.model

/**
 * 拣选业务分页结果
 */
data class MPickingPage<T>(
    val records: List<T>,    // 当前页数据
    val pageNo: Int,         // 当前页码
    val pageSize: Int,       // 每页数量
    val total: Int           // 总记录数
)