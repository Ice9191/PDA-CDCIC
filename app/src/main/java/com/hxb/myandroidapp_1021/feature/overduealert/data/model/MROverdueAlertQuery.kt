package com.hxb.myandroidapp_1021.feature.overduealert.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MROverdueAlertQuery(
    val alarmType: String,            // 告警类型
    val handleStatus: String? = null, // 处理状态
    val beginTime: String? = null,    // 查询开始时间
    val endTime: String? = null,      // 查询结束时间
    val pageNo: Int? = null,          // 当前页码
    val pageSize: Int? = null         // 每页条数
)
