package com.hxb.myandroidapp_1021.feature.tempborrow.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRTempBorrowQuery(
    val keyword: String? = null, // 搜索关键词
    val status: String? = null,  // 状态
    val pageNo: Int,             // 当前页码
    val pageSize: Int            // 每页条数
)
