package com.hxb.myandroidapp_1021.feature.stockdetail.domain.model

import kotlinx.serialization.Serializable

/**
 * 单件库存业务信息，字段依据《工器具库对接-接口文档》IF-002 工器具库存明细查询响应。
 */
@Serializable
data class StockDetail(
    val rfidCode: String,
    val materialCode: String,
    val materialDesc: String,
    val unit: String,
    val category: String? = null,
    val stockStatus: String,
    val qualityStatus: String,
    val faultDesc: String? = null,
    val warehouseName: String,
    val locator: String? = null,
    val needCheck: Boolean? = null,
    val checkCycle: String? = null,
    val nextCheckDate: String? = null,
    val lastStocktakeTime: String? = null,
    val lastUpdateTime: String? = null
)

/**
 * 库存状态枚举，依据《工器具库对接-接口文档》3.1 节与 6.1 节。
 */
enum class StockStatus(val label: String) {
    IN_STOCK("在库"),
    BORROWED("借出"),
    INSPECTING("送检"),
    REPAIRING("送修"),
    SCRAPPED("报废"),
    LOST("遗失"),
    RETURNED("退货")
}

/**
 * 好坏件状态枚举，依据《工器具库对接-接口文档》3.1 节与 6.1 节。
 */
enum class QualityStatus(val label: String) {
    GOOD("好件"),
    BAD("坏件")
}

/**
 * 前端筛选条件，日期输入格式为 yyyy-MM-dd。
 * TODO: 字段未确定：IF-002 当前仅支持 stockStatus 与 warehouseName，其余筛选项待后端补充后透传。
 */
data class StockDetailFilterState(
    val stockStatus: StockStatus? = null,
    val qualityStatus: QualityStatus? = null,
    val warehouseName: String = "",
    val locator: String = "",
    val category: String? = null,
    val materialDesc: String = "",
    val startDate: String = "",
    val endDate: String = ""
)

/**
 * 库存明细分页结果，字段依据《工器具库对接-接口文档》1.2 节与 IF-002。
 */
data class StockDetailPage(
    val records: List<StockDetail>,
    val pageNo: Int,
    val pageSize: Int,
    val total: Int
)
