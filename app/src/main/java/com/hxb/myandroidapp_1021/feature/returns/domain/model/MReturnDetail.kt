package com.hxb.myandroidapp_1021.feature.returns.domain.model

import com.hxb.myandroidapp_1021.feature.returns.domain.enums.EReturnDetailStatus

data class MReturnDetail(
    val orderNo: String,            // 业务单号
    val lineNo: Int,                // 行号
    val rfid: String,               // RFID编码
    val itemCode: String,           // 物资编码
    val description: String,        // 物资描述
    val unit: String,               // 计量单位
    val createdBy: String,          // 创建人
    val createdAt: String,          // 创建时间
    val updatedBy: String,          // 更新人
    val updatedAt: String,          // 更新时间
    val actualLocation: String,     // 实际货位
    val status: EReturnDetailStatus // 状态
) {
    // 是否已上架
    val isPutaway: Boolean get() = status == EReturnDetailStatus.COMPLETED

    // 是否允许上架
    val canPutaway: Boolean get() = status == EReturnDetailStatus.PENDING
}
