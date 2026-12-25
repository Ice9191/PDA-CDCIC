package com.hxb.myandroidapp_1021.feedback.business.scanconfig

/**
 * 扫描配置页面普通反馈
 */
object ScanConfigFeedback {
    const val RESTORE_DEFAULTS_CONFIRM = "确定要将所有读取参数和标签过滤设置恢复为默认值吗？"
    const val LOAD_FAILED = "读取配置失败，请重新进入页面"
    const val SAVE_FAILED = "保存配置失败，请重试"
    const val MIN_COUNT_INVALID = "最低读取次数请填写大于等于 2 的整数"
    const val EPC_PATTERN_INVALID = "匹配内容请填写十六进制字符 0–9、A–F"
    const val EPC_LENGTH_INVALID = "EPC 长度请填写正整数，留空表示不限"
    const val EPC_LENGTH_MISMATCH = "EPC 长度与匹配内容不相符"
}
