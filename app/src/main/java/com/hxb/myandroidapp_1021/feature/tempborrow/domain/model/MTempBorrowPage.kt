package com.hxb.myandroidapp_1021.feature.tempborrow.domain.model

data class MTempBorrowPage(
    val records: List<MTempBorrowOrder>, // 当前页记录
    val pageNo: Int,                     // 当前页码
    val pageSize: Int,                   // 每页条数
    val total: Int                       // 总记录数
)
