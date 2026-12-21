package com.hxb.myandroidapp_1021.feature.picking.data.model

import kotlinx.serialization.Serializable

/**
 * 拣选单详情查询及关闭请求
 */
@Serializable
data class MRPickingOrder(
    val orderNo: String    // 拣选单号
)