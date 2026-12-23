package com.hxb.myandroidapp_1021.feature.putaway.presentation.confirm

import com.hxb.myandroidapp_1021.feature.putaway.domain.model.MPutawayDetail

data class MPutawayConfirmUiState(
    val isLoading: Boolean = true,                  // 正在加载明细
    val loadError: String? = null,                  // 明细加载失败原因
    val details: List<MPutawayDetail> = emptyList(),// 待上架明细
    val scanQuery: String = "",                     // 明细查询内容
    val selectedLineNo: String? = null,             // 当前查看的行号
    val scannedRfids: Set<String> = emptySet(),     // 本次已读标签
    val isScanning: Boolean = false,                // 正在扫描
    val isSubmitting: Boolean = false,              // 正在提交本批次
    val retryLocation: String? = null,              // 结果未确认时锁定的原货位
    val hasSubmitted: Boolean = false,              // 已有明细提交成功
    val notificationMessage: String? = null,        // 提示内容
    val notificationId: Int = 0                     // 提示序号
) {
    // 仅在明细加载成功且批次未提交时允许扫描
    val canScan: Boolean
        get() = !isLoading && loadError == null && !isSubmitting && details.isNotEmpty()

    // 当前抽屉对应的明细
    val selectedDetail: MPutawayDetail?
        get() = selectedLineNo?.let { line -> details.firstOrNull { it.lineNo == line } }

    // 按单号、物资信息或仓库筛选
    val visibleDetails: List<MPutawayDetail>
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
}
