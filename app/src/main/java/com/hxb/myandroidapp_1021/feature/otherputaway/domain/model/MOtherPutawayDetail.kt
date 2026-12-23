package com.hxb.myandroidapp_1021.feature.otherputaway.domain.model

import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawayDetailStatus

data class MOtherPutawayDetail(
    val lineNo: Int,                      // 行号
    val rfid: String,                     // RFID编码
    val itemCode: String,                 // 物资编码
    val description: String,              // 物资描述
    val unit: String,                     // 计量单位
    val location: String,                 // 货位
    val actualLocation: String,           // 实际货位
    val status: EOtherPutawayDetailStatus // 状态
)
