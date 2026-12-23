package com.hxb.myandroidapp_1021.feature.overduealert.domain.model

data class MOverdueAlertPage(
    val records: List<MOverdueAlert>, // 本页记录
    val pageNo: Int,                  // 当前页码
    val pageSize: Int,                // 每页条数
    val total: Int                    // 记录总数
)
