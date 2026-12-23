package com.hxb.myandroidapp_1021.feature.otherputaway.presentation.scan

import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.enums.EOtherPutawayDetailStatus
import com.hxb.myandroidapp_1021.feature.otherputaway.domain.model.MOtherPutawayOrder

data class MOtherPutawayToolScanItem(
    val lineNo: Int = 0,          // 行号
    val rfid: String = "",        // RFID编码
    val itemCode: String = "",    // 物资编码
    val description: String = "", // 物资描述
    val unit: String = "",        // 计量单位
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

    // 明细状态文案
    val statusLabel: String
        get() = EOtherPutawayDetailStatus.PENDING.label

    fun displayFields(): List<DisplayField> = listOf(
        DisplayField("物资编码", itemCode),
        DisplayField("物资描述", description),
        DisplayField("单位", unit),
        DisplayField("货位", location.ifBlank { "-" })
    )
}

data class MOtherPutawayScanUiState(
    val order: MOtherPutawayOrder? = null,                    // 当前单据
    val tools: List<MOtherPutawayToolScanItem> = emptyList(), // 本次核对明细
    val selectedLineNo: Int? = null,                          // 已选行号
    val showConfirmDrawer: Boolean = false,                   // 是否显示确认抽屉
    val showBatchPutawayDialog: Boolean = false,              // 是否显示批量上架弹窗
    val draftLocation: String = "",                           // 货位草稿
    val isLocationScanning: Boolean = false,                  // 是否正在扫描货位
    val isSubmitting: Boolean = false,                        // 是否正在提交
    val submitError: String? = null,                          // 提交错误提示
    val isScanning: Boolean = false,                          // 是否正在扫描
    val notificationMessage: String? = null,                  // 提示内容
    val notificationId: Int = 0                               // 提示序号
) {
    // 本次已读明细
    val readList: List<MOtherPutawayToolScanItem>
        get() = tools.filter { it.isRead }

    // 本次未读明细
    val unreadList: List<MOtherPutawayToolScanItem>
        get() = tools.filterNot { it.isRead }

    // 当前选中工具
    val selectedTool: MOtherPutawayToolScanItem?
        get() = tools.firstOrNull { it.lineNo == selectedLineNo }

    // 是否正在确认货位
    val isLocationConfirmOpen: Boolean
        get() = showConfirmDrawer || showBatchPutawayDialog
}
