package com.hxb.myandroidapp_1021.feature.overduealert.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.overduealert.data.model.MDOverdueAlert
import com.hxb.myandroidapp_1021.feature.overduealert.data.model.MROverdueAlertQuery
import com.hxb.myandroidapp_1021.feature.overduealert.data.remote.OverdueAlertApi
import com.hxb.myandroidapp_1021.feature.overduealert.domain.enums.EOverdueAlertHandleStatus
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.MOverdueAlert
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.MOverdueAlertPage
import com.hxb.myandroidapp_1021.feature.overduealert.domain.repository.OverdueAlertRepository
import com.hxb.myandroidapp_1021.feedback.business.overduealert.OverdueAlertApiError
import javax.inject.Inject

private const val OVERDUE_ALARM_TYPE = "超期未还"

/**
 * 超期告警网络数据源，按 IF-005 接口查询超期未还分页数据
 */
class OverdueAlertRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : OverdueAlertRepository {
    override suspend fun loadPage(
        pageNo: Int,
        pageSize: Int,
        handleStatus: EOverdueAlertHandleStatus?,
        startDate: String,
        endDate: String
    ): MOverdueAlertPage {
        val request = MROverdueAlertQuery(
            alarmType = OVERDUE_ALARM_TYPE,
            handleStatus = handleStatus?.label,
            beginTime = startDate.takeIf { it.isNotBlank() }?.let { "$it 00:00:00" },
            endTime = endDate.takeIf { it.isNotBlank() }?.let { "$it 23:59:59" },
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(OverdueAlertApi::class.java)
        val res = httpClient.request(api.queryAlarms(request), expectedStatus = 200)
            ?: throw NetworkException(OverdueAlertApiError.ALERT_LIST_DATA_NULL)
        return MOverdueAlertPage(
            records = res.rows.map { it.toDomain() },
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }

    private fun MDOverdueAlert.toDomain() = MOverdueAlert(
        alarmId = alarmId,
        alarmType = alarmType,
        workOrderNo = workOrderNo,
        borrowNo = borrowNo,
        borrower = borrower,
        rfidCode = rfidCode,
        materialCode = materialCode,
        materialDesc = materialDesc,
        borrowTime = borrowTime,
        shouldReturnTime = shouldReturnTime,
        overdueDays = overdueDays,
        handleStatus = handleStatus,
        happenTime = happenTime,
        alarmContent = alarmContent
    )
}
