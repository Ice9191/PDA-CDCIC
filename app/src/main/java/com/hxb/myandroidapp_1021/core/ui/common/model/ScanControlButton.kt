package com.hxb.myandroidapp_1021.core.ui.common.model

data class ScanControlButton(
    val text: String,              // 按钮文字
    val onClick: () -> Unit,       // 点击操作
    val enabled: Boolean = true    // 是否允许点击
)
