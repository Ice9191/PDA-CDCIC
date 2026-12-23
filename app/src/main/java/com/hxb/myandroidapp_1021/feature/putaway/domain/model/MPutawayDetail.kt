package com.hxb.myandroidapp_1021.feature.putaway.domain.model

import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayDetailStatus

data class MPutawayDetail(
    val orderNo: String,              // 上架单号
    val inboundLineNo: String,        // 入库行号
    val lineNo: String,               // 上架行号
    val status: EPutawayDetailStatus, // 上架状态
    val batchNo: String,              // 批次号
    val rfid: String,                 // 物资标签编码
    val itemCode: String,             // 物资编码
    val description: String,          // 物资描述
    val unit: String,                 // 单位
    val warehouse: String             // 仓库
) {
    // 已在库的明细不再参与本次上架
    val isCompleted: Boolean get() = status == EPutawayDetailStatus.COMPLETED
}
