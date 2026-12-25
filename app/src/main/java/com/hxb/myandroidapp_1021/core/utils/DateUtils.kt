package com.hxb.myandroidapp_1021.core.utils

import com.hxb.myandroidapp_1021.feedback.shared.ValidationMessage
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * 校验日期区间输入：格式为 yyyy-MM-dd 且开始不晚于结束；无错误返回 null
 */
fun dateRangeError(start: String, end: String): String? {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
    val allValid = listOf(start, end).all { value ->
        value.isBlank() || (value.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) &&
                runCatching { format.parse(value) }.isSuccess)
    }
    return when {
        !allValid -> ValidationMessage.INVALID_DATE_FORMAT
        start.isNotBlank() && end.isNotBlank() && start > end -> ValidationMessage.INVALID_DATE_RANGE
        else -> null
    }
}
