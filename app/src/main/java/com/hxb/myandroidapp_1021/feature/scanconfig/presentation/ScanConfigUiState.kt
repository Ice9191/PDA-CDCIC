package com.hxb.myandroidapp_1021.feature.scanconfig.presentation

import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigReadMode
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.MScanConfig

data class MScanConfigUiState(
    val selectedTab: Int = 0,                                     // 当前选项卡
    val form: MScanConfigForm = MScanConfigForm(),                // 配置草稿
    val notificationMessage: String? = null,                      // 提示内容
    val notificationId: Int = 0,                                  // 提示序号
    val isLoaded: Boolean = false,                                // 配置已加载
    val isSaving: Boolean = false                                 // 正在保存
) {
    // 加载完成且未保存时允许编辑和保存
    val canSave: Boolean get() = isLoaded && !isSaving
}

data class MScanConfigForm(
    val config: MScanConfig = MScanConfig.DEFAULT,                  // 当前配置
    val minCount: String = config.minCount.toString(),              // 最低读取次数输入值
    val epcLength: String = config.epcLength?.toString().orEmpty()  // EPC 长度输入值
) {
    // 连续模式允许设置触发方式、时长和次数过滤
    val continuous: Boolean get() = config.readMode == EScanConfigReadMode.CONTINUOUS

    fun toConfig(): MScanConfig = config.copy(
        minCount = minCount.toIntOrNull()?.takeIf { it >= 2 } ?: MScanConfig.DEFAULT.minCount,
        epcLength = epcLength.toIntOrNull()?.takeIf { it > 0 }
    )
}
