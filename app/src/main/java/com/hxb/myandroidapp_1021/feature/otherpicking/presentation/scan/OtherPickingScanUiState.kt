package com.hxb.myandroidapp_1021.feature.otherpicking.presentation.scan

import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.feature.otherpicking.domain.model.MOtherPickingOrder

data class MOtherPickingToolScanItem(
    val lineNo: Int = 0,          // 行号
    val rfid: String = "",        // RFID编码
    val itemCode: String = "",    // 物资编码
    val description: String = "", // 物资描述
    val unit: String = "",        // 计量单位
    val batchNo: String = "",     // 批次号
    val warehouse: String = "",   // 仓库
    val location: String = "",    // 货位
    val isRead: Boolean = false,  // 本次是否已读
    val readDate: String = ""     // 读取时间
) {
    // 行号文案
    val lineLabel: String
        get() = "行号 ${lineNo.toString().padStart(2, '0')}"

    // 卡片标题
    val cardTitle: String
        get() = rfid

    fun displayFields(): List<DisplayField> = listOf(
        DisplayField("物资编码", itemCode),
        DisplayField("物资描述", description),
        DisplayField("单位", unit),
        DisplayField("批次号", batchNo),
        DisplayField("仓库货位", "$warehouse / $location")
    )

    // 读取状态文案
    val scanStatusLabel: String
        get() = if (isRead) "已拣选" else "未拣选"
}

data class MOtherPickingScanUiState(
    val order: MOtherPickingOrder? = null,                    // 当前单据
    val tools: List<MOtherPickingToolScanItem> = emptyList(), // 本次核对明细
    val showConfirmDrawer: Boolean = false,                   // 是否显示确认抽屉
    val isSubmitting: Boolean = false,                        // 是否正在提交
    val submitSucceeded: Boolean = false,                     // 是否提交成功
    val submitError: String? = null,                          // 提交错误提示
    val isScanning: Boolean = false,                          // 是否正在扫描
    val notificationMessage: String? = null,                  // 提示内容
    val notificationId: Int = 0                               // 提示序号
) {
    // 本次已读明细
    val readList: List<MOtherPickingToolScanItem>
        get() = tools.filter { it.isRead }

    // 本次未读明细
    val unreadList: List<MOtherPickingToolScanItem>
        get() = tools.filterNot { it.isRead }
}
