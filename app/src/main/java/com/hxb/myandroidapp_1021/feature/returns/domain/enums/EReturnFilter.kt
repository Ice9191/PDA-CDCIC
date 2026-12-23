package com.hxb.myandroidapp_1021.feature.returns.domain.enums

enum class EReturnFilter(val status: EReturnOrderStatus?) {
    ALL(null),
    PENDING(EReturnOrderStatus.PENDING),
    PARTIALLY(EReturnOrderStatus.PARTIALLY),
    COMPLETED(EReturnOrderStatus.COMPLETED);

    // 筛选项显示名称
    val label: String get() = status?.label ?: "全部"
}
