package com.hxb.myandroidapp_1021.feature.overduealert.domain.enums

enum class EOverdueAlertHandleStatus(val label: String) {
    PENDING("待处理"),
    PROCESSING("处理中"),
    HANDLED("已处理"),
    CLOSED("已关闭")
}
