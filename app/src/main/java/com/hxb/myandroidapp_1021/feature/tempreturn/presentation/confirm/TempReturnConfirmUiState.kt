package com.hxb.myandroidapp_1021.feature.tempreturn.presentation.confirm

import com.hxb.myandroidapp_1021.feature.tempreturn.domain.model.MTempReturnOrder

data class MTempReturnConfirmUiState(
    val order: MTempReturnOrder? = null,     // 当前单据
    val returner: String = "",               // 归还人
    val workOrderNo: String = "",            // 工单号
    val returnLocation: String = "",         // 归还库位
    val remark: String = "",                 // 备注
    val infoDialogVisible: Boolean = false,  // 是否展示登记弹窗
    val draftReturner: String = "",          // 归还人草稿
    val draftWorkOrderNo: String = "",       // 工单号草稿
    val draftReturnLocation: String = "",    // 归还库位草稿
    val draftRemark: String = "",            // 备注草稿
    val infoError: String? = null,           // 登记错误提示
    val isSubmitting: Boolean = false,       // 是否正在提交
    val notificationMessage: String? = null, // 提示内容
    val notificationId: Int = 0,             // 提示序号
    val isLoading: Boolean = false           // 是否正在加载
)
