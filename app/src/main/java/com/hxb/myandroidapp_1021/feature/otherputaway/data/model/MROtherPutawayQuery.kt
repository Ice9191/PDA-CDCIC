package com.hxb.myandroidapp_1021.feature.otherputaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MROtherPutawayQuery(
    val keyword: String? = null,      // 搜索关键词
    val status: String? = null,       // 状态
    val upstreamType: String? = null, // 上游类型
    val pageNo: Int,                  // 当前页码
    val pageSize: Int                 // 每页条数
)
