package com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums

enum class EScanConfigEpcMatch(val label: String) {
    PREFIX("前缀匹配"),
    SUFFIX("后缀匹配"),
    CONTAINS("包含匹配"),
    EXACT("完全匹配")
}
