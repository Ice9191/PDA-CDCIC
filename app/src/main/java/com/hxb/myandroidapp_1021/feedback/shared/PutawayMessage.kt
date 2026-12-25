package com.hxb.myandroidapp_1021.feedback.shared

object PutawayMessage {
    const val RFID_CHECK_REQUIRED = "请先完成该器具的 RFID 核对"
    const val CONFIRM_PUTAWAY = "上架确认"
    const val SUCCESS = "上架成功"

    fun batchSuccess(count: Int): String = "已上架 $count 件工具"
}
