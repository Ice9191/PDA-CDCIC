package com.hxb.myandroidapp_1021.feature.overduealert.domain.model

data class MOverdueAlert(
    val alarmId: String,           // 告警编号
    val alarmType: String,         // 告警类型
    val workOrderNo: String?,      // 工单号
    val borrowNo: String?,         // 借用单号
    val borrower: String?,         // 借用人
    val rfidCode: String,          // RFID编码
    val materialCode: String,      // 物资编码
    val materialDesc: String?,     // 物资描述
    val borrowTime: String?,       // 借出时间
    val shouldReturnTime: String?, // 应还时间
    val overdueDays: Int?,         // 超期天数
    val handleStatus: String?,     // 处理状态
    val happenTime: String?,       // 发生时间
    val alarmContent: String?      // 告警内容
)
