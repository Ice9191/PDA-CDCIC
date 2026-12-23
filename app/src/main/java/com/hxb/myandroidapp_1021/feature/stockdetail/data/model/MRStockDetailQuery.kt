package com.hxb.myandroidapp_1021.feature.stockdetail.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MRStockDetailQuery(
    val rfidCode: String? = null,      // RFID编码
    val materialCode: String? = null,  // 物资编码
    val stockStatus: String? = null,   // 库存状态
    val warehouseName: String? = null, // 仓库名称
    val pageNo: Int? = null,           // 当前页码
    val pageSize: Int? = null          // 每页条数
)
