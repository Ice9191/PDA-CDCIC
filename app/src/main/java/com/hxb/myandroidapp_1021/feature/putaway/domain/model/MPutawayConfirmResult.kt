package com.hxb.myandroidapp_1021.feature.putaway.domain.model

data class MPutawayConfirmResult(
    val lineNo: String,   // 上架行号
    val success: Boolean, // 本行上架成功
    val message: String?  // 失败原因
)
