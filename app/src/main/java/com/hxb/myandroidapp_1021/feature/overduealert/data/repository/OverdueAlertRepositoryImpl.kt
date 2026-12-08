package com.hxb.myandroidapp_1021.feature.overduealert.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.HttpClient.NetworkError
import com.hxb.myandroidapp_1021.core.network.HttpClient.NetworkException
import com.hxb.myandroidapp_1021.feature.overduealert.data.remote.AlarmQueryRequest
import com.hxb.myandroidapp_1021.feature.overduealert.data.remote.OverdueAlertApi
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.OverdueAlertFilterState
import com.hxb.myandroidapp_1021.feature.overduealert.domain.model.OverdueAlertPage
import com.hxb.myandroidapp_1021.feature.overduealert.domain.repository.OverdueAlertRepository
import javax.inject.Inject

private const val OVERDUE_ALARM_TYPE = "超期未还"

/**
 * 超期告警网络数据源，按 IF-005 接口查询超期未还分页数据。
 */
class OverdueAlertRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : OverdueAlertRepository {
    override suspend fun loadPage(
        pageNo: Int,
        pageSize: Int,
        filter: OverdueAlertFilterState
    ): OverdueAlertPage {
        val request = AlarmQueryRequest(
            alarmType = OVERDUE_ALARM_TYPE,
            handleStatus = filter.handleStatus?.label,
            beginTime = filter.startDate.takeIf { it.isNotBlank() }?.let { "$it 00:00:00" },
            endTime = filter.endDate.takeIf { it.isNotBlank() }?.let { "$it 23:59:59" },
            pageNo = pageNo,
            pageSize = pageSize
        )
        val api = httpClient.retrofit.create(OverdueAlertApi::class.java)
        val res = httpClient.request(api.queryAlarms(request), expectedStatus = 200)
            ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        return OverdueAlertPage(
            records = res.rows,
            pageNo = res.pageNo,
            pageSize = res.pageSize,
            total = res.total
        )
    }
}
