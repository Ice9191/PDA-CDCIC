package com.hxb.myandroidapp_1021.core.ui.common.model

import androidx.compose.ui.graphics.Color

data class ToolInfoRow(
    val rfid: String,                // 工器具 RFID
    val name: String = "",           // 名称，留空时只显示 RFID
    val quantity: Int = 1,           // 未指定自定义文字时显示的数量
    val value: String? = null,       // 优先于数量显示的自定义文字
    val valueColor: Color? = null    // 自定义文字颜色，默认使用主题文字颜色
)
