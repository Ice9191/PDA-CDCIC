package com.hxb.myandroidapp_1021.feature.picking.data.model

import kotlinx.serialization.Serializable

/**
 * 拣选确认请求
 */
@Serializable
data class MRPickingConfirm(
    val orderNo: String,       // 拣选单号
    val rfids: List<String>    // 本批次已核对的 RFID 编码
)