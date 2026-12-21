package com.hxb.myandroidapp_1021.feature.picking.presentation.scan

import com.hxb.myandroidapp_1021.core.ui.common.DisplayField
import com.hxb.myandroidapp_1021.feature.picking.domain.model.MPickingOrder

/**
 * 单件器具的本次读签状态，独立于后端明细状态。
 */
data class MPickingToolScanItem(
    val lineNo: Int = 0,             // 拣选单行号
    val description: String = "",    // 物料描述
    val itemCode: String = "",       // 物料编码
    val rfid: String = "",           // RFID 编码
    val batchNo: String = "",        // 批次号
    val warehouse: String = "",      // 仓库
    val location: String = "",       // 推荐货位
    val unit: String = "",           // 计量单位
    val isRead: Boolean = false,     // 本次是否已读
    val readDate: String = ""        // 读签时间
) {
    // 本次读签状态文案
    internal val scanStatusLabel: String
        get() = if (isRead) "已拣选" else "未拣选"

    // 扫描和人工拣选共用的卡片字段
    internal fun displayFields(): List<DisplayField> = listOf(
        DisplayField("RFID编码", rfid),
        DisplayField("批次号", batchNo),
        DisplayField("仓库", warehouse),
        DisplayField("推荐货位", location),
        DisplayField("单位", unit)
    )
}

/**
 * 拣选扫描页面状态
 */
data class MPickingScanUiState(
    val isLoading: Boolean = false,                         // 是否正在加载
    val order: MPickingOrder? = null,                       // 当前拣选单
    val tools: List<MPickingToolScanItem> = emptyList(),    // 本次作业器具
    val showConfirmDrawer: Boolean = false,                 // 是否显示确认抽屉
    val isSubmitting: Boolean = false,                      // 是否正在提交
    val submittedOrder: MPickingOrder? = null,              // 提交成功后待回写的单据
    val submitError: String? = null,                        // 提交错误提示
    val isScanning: Boolean = false,                        // 是否正在盘存
    val notificationMessage: String? = null,                // 提示消息
    val notificationId: Int = 0                             // 消息序号
) {
    // 本批次是否提交成功
    val submitSucceeded: Boolean get() = submittedOrder != null

    // 已读器具
    val readList: List<MPickingToolScanItem> get() = tools.filter { it.isRead }

    // 未读器具
    val unreadList: List<MPickingToolScanItem> get() = tools.filterNot { it.isRead }
}
