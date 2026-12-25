package com.hxb.myandroidapp_1021.feedback.shared

object PickingMessage {
    const val CONFIRM_BATCH = "确认本批次拣选"

    fun batchSummary(count: Int): String = "本批次拣选共 $count 件"
}
