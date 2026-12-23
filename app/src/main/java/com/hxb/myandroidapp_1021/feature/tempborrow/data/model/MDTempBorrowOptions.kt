package com.hxb.myandroidapp_1021.feature.tempborrow.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MDTempBorrowOptions(
    val workshops: List<String>,                   // 车间选项
    val workGroups: List<String>,                  // 工班选项
    val borrowers: List<String>,                   // 借用人选项
    val inventory: List<MDTempBorrowInventoryItem> // 在库器具
)
