package com.hxb.myandroidapp_1021.feature.putaway.domain.model

data class MPutawayRequest(
    val orderNo: String,  // 上架单号
    val lineNo: String,   // 上架行号
    val rfid: String,     // 物资标签编码
    val location: String, // 货位码
    val operator: String  // 上架人
)
