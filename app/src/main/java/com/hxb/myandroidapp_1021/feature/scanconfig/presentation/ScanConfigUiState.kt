package com.hxb.myandroidapp_1021.feature.scanconfig.presentation

data class ScanConfigUiState(
    val selectedTab: Int = 0,
    val form: ScanConfigForm = ScanConfigForm(),
    val notificationMessage: String? = null,
    val notificationId: Int = 0,
    val isLoaded: Boolean = false,
    val isSaving: Boolean = false
) {
    val canSave: Boolean get() = isLoaded && !isSaving
}

// 仅用于界面交互，功率和时间选项沿用设计稿中的示例值。
data class ScanConfigForm(
    val power: Int = 22,
    val session: String = "S1",
    val target: String = "A",
    val readMode: String = "连续读取",
    val singleReadTimeout: String = "3 秒",
    val trigger: String = "按键切换",
    val duration: String = "不限时",
    val autoStop: Boolean = true,
    val sound: Boolean = true,
    val barcodeTimeout: String = "5 秒",
    val countEnabled: Boolean = false,
    val minCount: String = "3",
    val countWindow: String = "1 秒",
    val epcEnabled: Boolean = false,
    val epcPolicy: String = "白名单",
    val epcMatch: String = "前缀匹配",
    val epcPattern: String = "",
    val epcLength: String = ""
) {
    val continuous: Boolean get() = readMode == "连续读取"
}
