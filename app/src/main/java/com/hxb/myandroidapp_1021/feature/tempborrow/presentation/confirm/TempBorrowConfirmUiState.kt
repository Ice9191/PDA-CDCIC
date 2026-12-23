package com.hxb.myandroidapp_1021.feature.tempborrow.presentation.confirm

import com.hxb.myandroidapp_1021.feature.tempborrow.domain.model.MTempBorrowOrder

data class MTempBorrowConfirmUiState(
    val order: MTempBorrowOrder? = null,     // 当前单据
    val isSubmitting: Boolean = false,       // 是否正在提交
    val notificationMessage: String? = null, // 提示内容
    val notificationId: Int = 0,             // 提示序号
    val isLoading: Boolean = false           // 是否正在加载
)
