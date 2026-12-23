package com.hxb.myandroidapp_1021.feature.putaway.domain.model

data class MPutawayOrderPage(
    val records: List<MPutawayOrder>, // 上架单列表
    val pageNo: Int,                  // 页码
    val pageSize: Int,                // 每页条数
    val total: Int                    // 总条数
)
