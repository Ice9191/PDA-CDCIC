package com.hxb.myandroidapp_1021.feature.login.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.login.data.model.MRLoginRequest
import com.hxb.myandroidapp_1021.feature.login.data.remote.LoginApi
import com.hxb.myandroidapp_1021.feature.login.domain.model.MLoginUser
import com.hxb.myandroidapp_1021.feature.login.domain.repository.LoginRepository
import com.hxb.myandroidapp_1021.feedback.business.login.LoginApiError
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.Instant

class LoginRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : LoginRepository {
    override suspend fun login(username: String, password: String): MLoginUser {
        val request = MRLoginRequest(username = username, password = password)
        val retrofit = httpClient.retrofit
        val loginApi = retrofit.create(LoginApi::class.java)
        val res = httpClient.request(loginApi.login(request), expectedStatus = 200) {
            if (it == null) throw NetworkException(LoginApiError.LOGIN_DATA_NULL)
            val expiresAt = Instant.parseOrNull(it.expiresAt)
            if (it.token.isBlank() || expiresAt == null || expiresAt <= Clock.System.now()) {
                throw NetworkException(LoginApiError.INVALID_CREDENTIALS)
            }
        } ?: throw NetworkException(LoginApiError.LOGIN_RESULT_NULL)
        httpClient.saveSession(retrofit, res.token, res.expiresAt)
        return MLoginUser(userName = res.userName, userRole = res.userRole)
    }

    override suspend fun logout() {
        httpClient.clearToken()
    }
}
