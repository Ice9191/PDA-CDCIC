package com.hxb.myandroidapp_1021.feature.putaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRPutawayConfirm(
    val orderNo: String,                  // 上架单号
    val location: String,                 // 目标货位码
    val items: List<MRPutawayConfirmItem> // 本批已读明细
)
