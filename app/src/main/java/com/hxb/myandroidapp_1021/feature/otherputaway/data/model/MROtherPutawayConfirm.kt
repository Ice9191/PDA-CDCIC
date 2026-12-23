package com.hxb.myandroidapp_1021.feature.otherputaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MROtherPutawayConfirm(
    val orderNo: String,                // 业务单号
    val locationCode: String,           // 实际货位码
    val items: List<MROtherPutawayLine> // 本批明细
)
