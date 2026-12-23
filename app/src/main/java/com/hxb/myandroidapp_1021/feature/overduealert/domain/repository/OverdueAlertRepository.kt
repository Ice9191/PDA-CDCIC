package com.hxb.myandroidapp_1021.feature.overduealert.domain.repository

import com.hxb.myandroidapp_1021.feature.overduealert.domain.enums.EOverdueAlertHandleStatus
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.MOverdueAlertPage

/**
 * 超期告警查询入口，对应《工器具库对接-接口文档》IF-005 告警查询
 * 告警由系统定时任务按未还清单的超期明细生成，PDA 只查询展示，不提供生成、催还或闭环操作
 */
interface OverdueAlertRepository {
    /**
     * 按页与筛选条件查询超期未还告警记录
     */
    suspend fun loadPage(
        pageNo: Int,
        pageSize: Int,
        handleStatus: EOverdueAlertHandleStatus?,
        startDate: String,
        endDate: String
    ): MOverdueAlertPage
}
