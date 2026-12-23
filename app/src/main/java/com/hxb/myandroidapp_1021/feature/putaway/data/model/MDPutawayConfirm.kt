package com.hxb.myandroidapp_1021.feature.putaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDPutawayConfirm(
    val orderNo: String,                      // 上架单号
    val results: List<MDPutawayConfirmResult> // 逐行处理结果
)
