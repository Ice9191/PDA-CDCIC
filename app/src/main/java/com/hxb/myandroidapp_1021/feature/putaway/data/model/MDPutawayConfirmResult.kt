package com.hxb.myandroidapp_1021.feature.putaway.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDPutawayConfirmResult(
    val lineNo: String,         // 上架行号
    val success: Boolean,       // 本行上架成功
    val message: String? = null // 失败原因，成功时可省略
)
