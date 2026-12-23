package com.hxb.myandroidapp_1021.feature.returns.presentation.scan

import com.hxb.myandroidapp_1021.core.ui.common.model.DisplayField
import com.hxb.myandroidapp_1021.feature.returns.domain.enums.EReturnDetailStatus
import com.hxb.myandroidapp_1021.feature.returns.domain.model.MReturnOrder

data class MReturnToolScanItem(
    val lineNo: Int = 0,                                           // 行号
    val description: String = "",                                  // 物资描述
    val itemCode: String = "",                                     // 物资编码
    val rfid: String = "",                                         // RFID编码
    val unit: String = "",                                         // 计量单位
    val actualLocation: String = "",                               // 实际货位
    val status: EReturnDetailStatus = EReturnDetailStatus.PENDING, // 状态
    val isRead: Boolean = false,                                   // 本次是否已读
    val readDate: String = ""                                      // 读取时间
) {
    // 是否允许上架
    val canPutaway: Boolean get() = status == EReturnDetailStatus.PENDING

    fun displayFields(): List<DisplayField> = listOf(
        DisplayField("RFID编码", rfid),
        DisplayField("物资编码", itemCode),
        DisplayField("单位", unit),
        DisplayField("实际货位", actualLocation.ifBlank { "-" })
    )
}

data class MReturnScanUiState(
    val order: MReturnOrder? = null,                    // 当前单据
    val tools: List<MReturnToolScanItem> = emptyList(), // 本次核对明细
    val selectedLineId: Int? = null,                    // 已选行号
    val showConfirmDrawer: Boolean = false,             // 是否显示确认抽屉
    val showBatchPutawayDialog: Boolean = false,        // 是否显示批量上架弹窗
    val draftLocation: String = "",                     // 货位草稿
    val isLocationScanning: Boolean = false,            // 是否正在扫描货位
    val isSubmitting: Boolean = false,                  // 是否正在提交
    val submitError: String? = null,                    // 提交错误提示
    val isScanning: Boolean = false,                    // 是否正在扫描
    val notificationMessage: String? = null,            // 提示内容
    val notificationId: Int = 0                         // 提示序号
) {
    // 本次已读明细
    val readList: List<MReturnToolScanItem> get() = tools.filter { it.isRead }
    // 已读且可上架的明细
    val readPutawayTools: List<MReturnToolScanItem> get() = readList.filter { it.canPutaway }
    // 本次未读明细
    val unreadList: List<MReturnToolScanItem> get() = tools.filterNot { it.isRead }
    // 当前选中工具
    val selectedTool: MReturnToolScanItem? get() = tools.firstOrNull { it.lineNo == selectedLineId }
    // 是否正在确认货位
    val isLocationConfirmOpen: Boolean get() = showConfirmDrawer || showBatchPutawayDialog
}
