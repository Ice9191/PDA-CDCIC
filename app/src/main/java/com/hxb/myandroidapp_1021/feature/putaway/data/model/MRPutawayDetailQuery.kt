package com.hxb.myandroidapp_1021.feature.putaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRPutawayDetailQuery(
    val orderNo: String,      // 上架单号
    val pageNo: Int? = null,  // 页码
    val pageSize: Int? = null // 每页条数
)
