package com.hxb.myandroidapp_1021.feature.picking.data.model

import kotlinx.serialization.Serializable

/**
 * 工班响应数据
 */
@Serializable
data class MDPickingWorkGroup(
    val code: String,    // 工班编码
    val name: String     // 工班名称
)