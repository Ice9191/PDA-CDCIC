package com.hxb.myandroidapp_1021.feature.dashboard.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.dashboard.data.model.MDDashboardMenuItem
import com.hxb.myandroidapp_1021.feature.dashboard.data.model.MDDashboardMenuSection
import com.hxb.myandroidapp_1021.feature.dashboard.data.model.MDDashboardUser
import com.hxb.myandroidapp_1021.feature.dashboard.data.remote.DashboardApi
import com.hxb.myandroidapp_1021.feature.dashboard.domain.model.MDashboardMenuItem
import com.hxb.myandroidapp_1021.feature.dashboard.domain.model.MDashboardMenuSection
import com.hxb.myandroidapp_1021.feature.dashboard.domain.model.MDashboardUser
import com.hxb.myandroidapp_1021.feature.dashboard.domain.repository.DashboardRepository
import com.hxb.myandroidapp_1021.feedback.business.dashboard.DashboardApiError
import javax.inject.Inject

class DashboardRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : DashboardRepository {
    override suspend fun loadDashboard(): MDashboardUser {
        val api = httpClient.retrofit.create(DashboardApi::class.java)
        val res = httpClient.request(api.getUserInfo(), expectedStatus = 200)
            ?: throw NetworkException(DashboardApiError.USER_DATA_NULL)
        return res.toDomain()
    }

    private fun MDDashboardUser.toDomain() = MDashboardUser(
        userName = userName,
        userRole = userRole,
        expiresAt = expiresAt,
        menuPermissions = menuPermissions.map { it.toDomain() }
    )

    private fun MDDashboardMenuSection.toDomain() = MDashboardMenuSection(
        title = title,
        allowed = allowed,
        items = items.map { it.toDomain() }
    )

    private fun MDDashboardMenuItem.toDomain() = MDashboardMenuItem(
        route = route,
        title = title,
        allowed = allowed
    )
}
