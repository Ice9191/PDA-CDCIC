package com.hxb.myandroidapp_1021.core.paging.model

data class PagedResult<T>(
    val records: List<T>,    // 当前页记录
    val pageNo: Int,         // 当前页码
    val pageSize: Int,       // 每页数量
    val total: Int           // 当前查询条件下的总记录数
)
