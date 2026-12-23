package com.hxb.myandroidapp_1021.feature.serverconfig.presentation

import com.hxb.myandroidapp_1021.feature.serverconfig.domain.enums.EServerConfigConnectionStatus
import com.hxb.myandroidapp_1021.feature.serverconfig.domain.model.MServerConfig

/**
 * 前端表单和连接测试状态，连接结果不作为数据库列
 */
data class MServerConfigUiState(
    val ipAddress: String = "",                                                                   // 服务器地址
    val port: String = "",                                                                        // 端口号
    val connectionStatus: EServerConfigConnectionStatus = EServerConfigConnectionStatus.UNTESTED, // 连接测试状态
    val isTesting: Boolean = false,                                                               // 是否正在测试
    val isSaving: Boolean = false,                                                                // 是否正在保存
    val savedConfig: MServerConfig? = null,                                                       // 已保存的服务器配置
    val saveErrorMessage: String? = null,                                                         // 保存错误提示
    val notificationMessage: String? = null,                                                      // 提示内容
    val notificationId: Int = 0                                                                   // 提示序号
) {
    // 测试和保存操作互斥
    val actionsEnabled: Boolean get() = !isTesting && !isSaving

    // 测试期间保留进度提示，地址改变后旧结果失效
    val displayStatus: EServerConfigConnectionStatus
        get() = if (isTesting) EServerConfigConnectionStatus.TESTING else connectionStatus

    // 连接测试结果文案
    val statusText: String
        get() = when (displayStatus) {
            EServerConfigConnectionStatus.UNTESTED -> "尚未测试"
            EServerConfigConnectionStatus.TESTING -> "正在测试..."
            EServerConfigConnectionStatus.SUCCESS -> "连接成功"
            EServerConfigConnectionStatus.FAILURE -> "连接失败"
        }
}
