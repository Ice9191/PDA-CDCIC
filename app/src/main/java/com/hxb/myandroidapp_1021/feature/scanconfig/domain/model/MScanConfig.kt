package com.hxb.myandroidapp_1021.feature.scanconfig.domain.model

import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigEpcMatch
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigEpcPolicy
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigReadMode
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigSession
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigTarget
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigTriggerMode

data class MScanConfig(
    val power: Int,                      // 发射功率（dBm）
    val session: EScanConfigSession,     // 会话机制
    val target: EScanConfigTarget,       // 翻转状态
    val readMode: EScanConfigReadMode,   // 读取模式
    val singleReadTimeoutMs: Long,       // 单次读取超时（毫秒）
    val trigger: EScanConfigTriggerMode, // 连续读取触发方式
    val durationMs: Long?,               // 连续读取时长（毫秒），空表示不限
    val autoStop: Boolean,               // 全部读完后自动停止
    val sound: Boolean,                  // 读取成功提示音
    val barcodeTimeoutMs: Long,          // 扫码超时（毫秒）
    val countEnabled: Boolean,           // 启用次数过滤
    val minCount: Int,                   // 最低读取次数
    val countWindowMs: Long,             // 统计窗口（毫秒）
    val epcEnabled: Boolean,             // 启用EPC过滤
    val epcPolicy: EScanConfigEpcPolicy, // 黑白名单规则
    val epcMatch: EScanConfigEpcMatch,   // EPC匹配方式
    val epcPattern: String,              // 十六进制匹配内容
    val epcLength: Int?                  // EPC字符数，空表示不限
) {
    // 当前配置是否使用按住读取模式
    val isHoldMode: Boolean
        get() = readMode == EScanConfigReadMode.CONTINUOUS &&
                trigger == EScanConfigTriggerMode.HOLD

    companion object {
        val DEFAULT = MScanConfig(
            power = 22,
            session = EScanConfigSession.S1,
            target = EScanConfigTarget.A,
            readMode = EScanConfigReadMode.CONTINUOUS,
            singleReadTimeoutMs = 3000L,
            trigger = EScanConfigTriggerMode.TOGGLE,
            durationMs = null,
            autoStop = true,
            sound = true,
            barcodeTimeoutMs = 5000L,
            countEnabled = false,
            minCount = 3,
            countWindowMs = 1000L,
            epcEnabled = false,
            epcPolicy = EScanConfigEpcPolicy.WHITE_LIST,
            epcMatch = EScanConfigEpcMatch.PREFIX,
            epcPattern = "",
            epcLength = null
        )
    }
}
