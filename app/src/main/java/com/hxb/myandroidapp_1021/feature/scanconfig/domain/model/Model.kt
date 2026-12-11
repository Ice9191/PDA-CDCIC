package com.hxb.myandroidapp_1021.feature.scanconfig.domain.model

import com.hxb.myandroidapp_1021.navigation.ScanConfig

enum class ReadMode {
    SINGLE,
    CONTINUOUS
}

enum class TriggerMode {
    TOGGLE,
    HOLD
}

enum class EpcPolicy {
    WHITE_LIST,
    BLACK_LIST
}

enum class EpcMatch {
    PREFIX,
    SUFFIX,
    CONTAINS,
    EXACT
}

data class ScanConfigModel(
    val power: Int = 22,
    val readMode: ReadMode = ReadMode.CONTINUOUS,
    val trigger: TriggerMode = TriggerMode.TOGGLE,
    val durationMs: Long? = null,
    val autoStop: Boolean = true,
    val sound: Boolean = true,
    val barcodeTimeoutMs: Long = 5000L,
    val countEnabled: Boolean = false,
    val minCount: Int = 3,
    val countWindowMs: Long = 1000L,
    val epcEnabled: Boolean = false,
    val epcPolicy: EpcPolicy = EpcPolicy.WHITE_LIST,
    val epcMatch: EpcMatch = EpcMatch.PREFIX,
    val epcPattern: String = "",
    val epcLength: Int? = null
)