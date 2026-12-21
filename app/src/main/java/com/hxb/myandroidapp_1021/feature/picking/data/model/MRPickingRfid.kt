package com.hxb.myandroidapp_1021.feature.picking.data.model

import kotlinx.serialization.Serializable

/**
 * 根据 EPC 查询 RFID 请求
 */
@Serializable
data class MRPickingRfid(
    val epc: String    // 原始 EPC 编码
)