package com.hxb.myandroidapp_1021.feature.returns.domain.enums

enum class EReturnDetailStatus(val label: String) {
    PENDING("待上架"),
    COMPLETED("已上架"),
    DAMAGED("损坏"),
    PENDING_INSPECTION("待送检")
}
