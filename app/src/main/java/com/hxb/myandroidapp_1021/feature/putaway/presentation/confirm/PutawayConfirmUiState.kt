package com.hxb.myandroidapp_1021.feature.putaway.presentation.confirm

import com.hxb.myandroidapp_1021.feature.putaway.domain.enums.EPutawayScanStatus
import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayDetail

data class MPutawayConfirmUiState(
    val isLoading: Boolean = true,                  // 正在加载明细
    val loadError: String? = null,                  // 明细加载失败原因
    val details: List<MPutawayDetail> = emptyList(),// 全部上架明细
    val scanQuery: String = "",                     // 明细查询内容
    val filter: EPutawayScanStatus? = null,         // 空值表示全部状态
    val selectedLineNo: String? = null,             // 当前查看的行号
    val scannedRfids: Set<String> = emptySet(),     // 本次已读标签
    val readingRfid: Boolean = false,               // 正在读取工器具标签
    val readingLocation: Boolean = false,           // 正在扫描库位码
    val isSubmitting: Boolean = false,              // 正在提交本批次
    val retryLocation: String? = null,              // 结果未确认时锁定的原货位
    val hasSubmitted: Boolean = false,              // 已有明细提交成功
    val notificationMessage: String? = null,        // 提示内容
    val notificationId: Int = 0                     // 提示序号
) {
    // 仅在明细加载成功且批次未提交时允许扫描
    val canScan: Boolean
        get() = !isLoading && loadError == null && !isSubmitting && details.any { !it.isCompleted }

    // 当前抽屉对应的明细
    val selectedDetail: MPutawayDetail?
        get() = selectedLineNo?.let { line -> details.firstOrNull { it.lineNo == line } }

    // 当前批次读签状态与后端在库状态分开维护
    val MPutawayDetail.scanStatus: EPutawayScanStatus
        get() = when {
            isCompleted -> EPutawayScanStatus.COMPLETED
            rfid in scannedRfids -> EPutawayScanStatus.SCANNED
            else -> EPutawayScanStatus.PENDING
        }

    // 按单号、物资信息或仓库筛选
    private val searchResults: List<MPutawayDetail>
        get() {
            val query = scanQuery.trim()
            if (query.isEmpty()) return details
            return details.filter {
                it.orderNo.contains(query, true) ||
                        it.lineNo.contains(query, true) ||
                        it.rfid.contains(query, true) ||
                        it.itemCode.contains(query, true) ||
                        it.description.contains(query, true) ||
                        it.warehouse.contains(query, true) ||
                        it.batchNo.contains(query, true)
            }
        }

    // 在搜索结果内统计各状态的数量
    val statusCounts: Map<EPutawayScanStatus, Int>
        get() = searchResults.groupingBy { it.scanStatus }.eachCount()

    // 列表按原始行序展示
    val visibleDetails: List<MPutawayDetail>
        get() = if (filter == null) searchResults else searchResults.filter { it.scanStatus == filter }
}
