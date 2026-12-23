package com.hxb.myandroidapp_1021.feature.overduealert.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDOverdueAlert(
    val alarmId: String,                  // 告警编号
    val alarmType: String,                // 告警类型
    val workOrderNo: String? = null,      // 工单号
    val borrowNo: String? = null,         // 借用单号
    val borrower: String? = null,         // 借用人
    val rfidCode: String,                 // RFID编码
    val materialCode: String,             // 物资编码
    val materialDesc: String? = null,     // 物资描述
    val borrowTime: String? = null,       // 借出时间
    val shouldReturnTime: String? = null, // 应还时间
    val overdueDays: Int? = null,         // 超期天数
    val handleStatus: String? = null,     // 处理状态
    val happenTime: String? = null,       // 发生时间
    val alarmContent: String? = null      // 告警内容
)
