package com.hxb.myandroidapp_1021.feature.otherputaway.domain.model

data class MOtherPutawayPage(
    val records: List<MOtherPutawayOrder>, // 当前页记录
    val pageNo: Int,                       // 当前页码
    val pageSize: Int,                     // 每页条数
    val total: Int                         // 总记录数
)
