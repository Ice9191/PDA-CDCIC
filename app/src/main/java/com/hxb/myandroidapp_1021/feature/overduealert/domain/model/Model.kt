package com.hxb.myandroidapp_1021.feature.overduealert.domain.model

import kotlinx.serialization.Serializable

/**
 * 超期告警业务数据，字段依据《工器具库对接-接口文档》3.4 节 IF-005 告警查询响应（仅超期未还）。
 */
@Serializable
data class OverdueAlert(
    val alarmId: String,
    val alarmType: String,
    val workOrderNo: String? = null,
    val borrowNo: String? = null,
    val borrower: String? = null,
    val rfidCode: String,
    val materialCode: String,
    val materialDesc: String? = null,
    val borrowTime: String? = null,
    val shouldReturnTime: String? = null,
    val overdueDays: Int? = null,
    val handleStatus: String? = null,
    val happenTime: String? = null,
    val alarmContent: String? = null
)

/**
 * 告警处理状态枚举，依据《工器具库对接-接口文档》3.4 节与 6.1 节。
 */
enum class AlarmHandleStatus(val label: String) {
    PENDING("待处理"),
    PROCESSING("处理中"),
    HANDLED("已处理"),
    CLOSED("已关闭")
}

/**
 * 前端筛选条件，日期输入格式为 yyyy-MM-dd。
 */
data class OverdueAlertFilterState(
    val handleStatus: AlarmHandleStatus? = null,
    val startDate: String = "",
    val endDate: String = ""
)

/**
 * 超期告警分页结果，字段依据《工器具库对接-接口文档》1.2 节与 IF-005。
 */
data class OverdueAlertPage(
    val records: List<OverdueAlert>,
    val pageNo: Int,
    val pageSize: Int,
    val total: Int
)
