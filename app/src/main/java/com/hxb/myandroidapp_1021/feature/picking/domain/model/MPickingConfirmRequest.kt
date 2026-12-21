package com.hxb.myandroidapp_1021.feature.picking.domain.model

/**
 * 本批次拣选确认请求
 */
data class MPickingConfirmRequest(
    val orderNo: String,       // 拣选单号
    val rfids: List<String>    // 本批次已核对的 RFID 编码
)
