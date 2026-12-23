package com.hxb.myandroidapp_1021.feature.putaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRPutawayQuery(
    val keyword: String? = null, // 单号关键词
    val status: String? = null,  // 上架状态
    val pageNo: Int? = null,     // 页码
    val pageSize: Int? = null    // 每页条数
)
