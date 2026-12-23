package com.hxb.myandroidapp_1021.feature.tempreturn.domain.model

data class MTempReturnPage(
    val records: List<MTempReturnOrder>, // 当前页记录
    val pageNo: Int,                     // 当前页码
    val pageSize: Int,                   // 每页条数
    val total: Int                       // 总记录数
)
