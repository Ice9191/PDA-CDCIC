package com.hxb.myandroidapp_1021.feature.picking.domain.enums

/**
 * 拣选单状态
 */
enum class EPickingStatus(val label: String) {
    UNPICKED("未拣选"),
    PARTIALLY_PICKED("部分拣选"),
    PICKED("已拣选"),
    CLOSED("已关闭")
}
