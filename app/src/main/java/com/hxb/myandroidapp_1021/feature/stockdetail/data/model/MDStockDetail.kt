package com.hxb.myandroidapp_1021.feature.stockdetail.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDStockDetail(
    val rfidCode: String,                  // RFID编码
    val materialCode: String,              // 物资编码
    val materialDesc: String,              // 物资描述
    val unit: String,                      // 计量单位
    val category: String? = null,          // 物资分类
    val stockStatus: String,               // 库存状态
    val qualityStatus: String,             // 好坏件状态
    val faultDesc: String? = null,         // 故障描述
    val warehouseName: String,             // 仓库名称
    val locator: String? = null,           // 货位
    val needCheck: Boolean? = null,        // 是否送检
    val checkCycle: String? = null,        // 送检周期
    val nextCheckDate: String? = null,     // 下次送检日期
    val lastStocktakeTime: String? = null, // 最后盘点时间
    val lastUpdateTime: String? = null     // 最后更新时间
)
