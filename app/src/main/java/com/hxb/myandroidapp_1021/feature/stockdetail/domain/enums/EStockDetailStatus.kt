package com.hxb.myandroidapp_1021.feature.stockdetail.domain.enums

enum class EStockDetailStatus(val label: String) {
    IN_STOCK("在库"),
    BORROWED("借出"),
    INSPECTING("送检"),
    REPAIRING("送修"),
    SCRAPPED("报废"),
    LOST("遗失"),
    RETURNED("退货")
}
