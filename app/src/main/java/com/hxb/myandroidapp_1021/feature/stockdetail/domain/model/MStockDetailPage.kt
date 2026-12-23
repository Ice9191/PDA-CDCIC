package com.hxb.myandroidapp_1021.feature.stockdetail.domain.model

data class MStockDetailPage(
    val records: List<MStockDetail>, // 本页记录
    val pageNo: Int,                 // 当前页码
    val pageSize: Int,               // 每页条数
    val total: Int                   // 记录总数
)
