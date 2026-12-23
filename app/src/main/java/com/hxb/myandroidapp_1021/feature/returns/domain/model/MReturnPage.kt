package com.hxb.myandroidapp_1021.feature.returns.domain.model

data class MReturnPage(
    val records: List<MReturnOrder>, // 当前页记录
    val pageNo: Int,                 // 当前页码
    val pageSize: Int,               // 每页条数
    val total: Int                   // 总记录数
)
