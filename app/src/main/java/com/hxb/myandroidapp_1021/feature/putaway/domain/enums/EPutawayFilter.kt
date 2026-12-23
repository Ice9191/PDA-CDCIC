package com.hxb.myandroidapp_1021.feature.putaway.domain.enums

enum class EPutawayFilter(val status: EPutawayOrderStatus?) {
    ALL(null),
    PENDING(EPutawayOrderStatus.PENDING),
    PARTIALLY(EPutawayOrderStatus.PARTIALLY),
    COMPLETED(EPutawayOrderStatus.COMPLETED);

    // 全部表示查询时省略状态条件
    val label: String get() = status?.label ?: "全部"
}
