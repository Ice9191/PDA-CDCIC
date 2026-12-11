package com.hxb.myandroidapp_1021.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * 其他拣选、其他上架共用的页面外壳，只接收展示内容和返回事件。
 */
@Composable
fun TaskPage(
    title: String,
    onBackClick: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = Color(0xFFF5F6F8),
        topBar = {
            TopAppBar(
                title = title,
                onBackClick = onBackClick
            )
        },
        bottomBar = bottomBar
    ) { padding ->
        Column(Modifier
            .fillMaxSize()
            .padding(padding), content = content)
    }
}


@composable
fun taskPage(
    title: String,
    onBackClick: () -> Unit,
    bottomBar:@Composable () -> Unit = {},
    content:@Composable ColumnScope.()-> Unit
){
    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = Color(0xFFF5F6F8),
        topBar = {
            TopAppBar(
                title = title,
                onBackClick = onBackClick
            )
        },
        bottomBar = bottomBar
    ){padding ->
        Column(
            Modifier.fillMaxSize().padding(padding),
            content = content
        )
    }
}

@Composable
fun taskPage(

)

private fun validateFilters(form: ScanConfigForm): String? {
    if (form.continuous && form.countEnabled && (form.minCount.toIntOrNull() ?: 0) < 2) {
        return "最低读取次数请填写大于等于 2 的整数"
    }
    if (!form.epcEnabled) return null
    if (!form.epcPattern.matches(Regex("^[0-9A-Fa-f]+$"))) {
        return "匹配内容请填写十六进制字符 0-9、A-F"
    }
    if (form.epcLength.isEmpty()) return null
    val length = form.epcLength.toIntOrNull()
    if (length == null || length < 1) return "EPC 长度请填写正整数，留空表示不限"
    if (length < form.epcPattern.length || (form.epcMatch == "完全匹配" && length != form.epcPattern.length)) {
        return "EPC 长度与匹配内容不相符"
    }
    return null
}