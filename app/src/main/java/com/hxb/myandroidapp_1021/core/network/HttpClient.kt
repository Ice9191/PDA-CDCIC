package com.hxb.myandroidapp_1021.core.network

import android.content.Context
import android.content.pm.ApplicationInfo
import com.hxb.myandroidapp_1021.core.network.NetworkSessionManager.Server
import com.hxb.myandroidapp_1021.core.network.NetworkSessionManager.Session
import com.hxb.myandroidapp_1021.core.network.annotation.ApiId
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.network.model.ApiResponse
import com.hxb.myandroidapp_1021.core.session.SessionRepository
import com.hxb.myandroidapp_1021.feedback.error.NetworkError
import com.hxb.myandroidapp_1021.feedback.other.formatNetworkMessage
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.io.InterruptedIOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.ResponseBody
import retrofit2.Invocation
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.awaitResponse
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.Call as RetrofitCall

val BASE_URL: String? = null

private const val BUSINESS_SUCCESS_CODE = 0

/**
 * 如何发送请求、接收响应、判断请求是否成功
 */
@Singleton
class HttpClient @Inject constructor(
    @ApplicationContext context: Context,
    sessionRepository: SessionRepository
) {
    @Serializable
    private data class ErrorBody(val message: String? = null)

    private class AuthenticationRequiredException :
        IOException(NetworkError.UNAUTHORIZED.userMessage)

    private class ServerChangedException : IOException(NetworkError.SERVER_CHANGED.userMessage)

    private val json = Json { ignoreUnknownKeys = true }
    private val diagnosticsEnabled =
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    private val sessions =
        NetworkSessionManager(sessionRepository, BASE_URL?.toHttpUrl()) { server ->
            createRetrofit(server.baseUrl) { request ->
                val taggedRequest = request.newBuilder().tag(Server::class.java, server).build()
                okHttpClient.newCall(taggedRequest)
            }
        }

    val baseUrl: HttpUrl?
        get() = sessions.current.server?.baseUrl

    val loginState = sessions.loginState

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(100, TimeUnit.SECONDS)
        // 将请求绑定到发起时的会话
        .addInterceptor { chain ->
            val request = chain.request()
            val server = request.tag(Server::class.java)
            val currentSession = sessions.current
            if (server !== currentSession.server) throw ServerChangedException()
            if (server?.requiresToken(request.url) != true) {
                return@addInterceptor chain.proceed(request)
            }

            if (currentSession.token == null) {
                sessions.requireLogin(currentSession, formatNetworkMessage(NetworkError.UNAUTHORIZED, request.apiId()))
                throw AuthenticationRequiredException()
            }

            chain.proceed(request.newBuilder().tag(Session::class.java, currentSession).build())
        }
        // 每次实际发送前重新检查目标地址和会话，包括重定向
        .addNetworkInterceptor { chain ->
            val request = chain.request()
            val server = request.tag(Server::class.java)
            val activeSession = sessions.current
            if (server !== activeSession.server) throw ServerChangedException()

            val currentSession = request.tag(Session::class.java)
            if (currentSession == null || server?.requiresToken(request.url) != true) {
                return@addNetworkInterceptor chain.proceed(
                    request.newBuilder().removeHeader("Authorization").build()
                )
            }
            if (currentSession !== activeSession) throw AuthenticationRequiredException()

            chain.proceed(
                request.newBuilder().header("Authorization", "Bearer ${currentSession.token}")
                    .build()
            )
        }
        .build()

    fun createRetrofit(
        baseUrl: HttpUrl,
        callFactory: Call.Factory
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .callFactory(callFactory)
            .addConverterFactory(json.asConverterFactory("application/json; charset=UTF-8".toMediaType()))
            .build()

    val retrofit: Retrofit
        get() = sessions.current.server?.retrofit
            ?: throw NetworkException(NetworkError.SERVER_NOT_CONFIGURED)

    suspend fun restoreSession() = sessions.restoreSession()

    suspend fun saveConfiguredBaseUrl(
        baseUrl: HttpUrl
    ) = sessions.saveConfiguredBaseUrl(baseUrl)

    suspend fun saveSession(
        retrofit: Retrofit,
        token: String,
        expiresAt: String
    ) = sessions.saveSession(retrofit, token, expiresAt)

    suspend fun clearToken() = sessions.clearToken()

    private fun Request.apiId(): String? =
        tag(Invocation::class.java)?.method()?.getAnnotation(ApiId::class.java)?.value

    private fun readErrorMessage(
        body: ResponseBody?
    ): String? {
        if (body == null) return null
        return try {
            json.decodeFromString<ErrorBody>(body.string()).message
        } catch (_: SerializationException) {
            null
        } catch (_: IOException) {
            null
        }
    }

    private suspend fun <T> awaitNetworkResponse(
        call: RetrofitCall<ApiResponse<T>>
    ): Response<ApiResponse<T>> =
        try {
            call.awaitResponse()
        } catch (error: SerializationException) {
            throw NetworkException(NetworkError.INVALID_RESPONSE, cause = error)
        } catch (error: AuthenticationRequiredException) {
            throw NetworkException(NetworkError.UNAUTHORIZED, cause = error)
        } catch (error: ServerChangedException) {
            throw NetworkException(NetworkError.SERVER_CHANGED, cause = error)
        } catch (error: InterruptedIOException) {
            throw NetworkException(NetworkError.TIMEOUT, cause = error)
        } catch (error: IOException) {
            throw NetworkException(NetworkError.TRANSPORT, cause = error)
        }

    /**
     * HTTP、业务和接口数据校验结束后记录同一条诊断日志；data 允许为 null 或省略
     */
    suspend fun <T> request(
        call: RetrofitCall<ApiResponse<T>>,
        expectedStatus: Int? = null,
        validateData: (T?) -> Unit = {}
    ): T? {
        val startTime = System.nanoTime()
        var response: Response<ApiResponse<T>>? = null
        val result = runCatching {
            val received = awaitNetworkResponse(call)
            response = received
            val data = validateResponse(received, expectedStatus)
            validateData(data)
            data
        }.onFailure { error ->
            if (error is NetworkException) {
                // 仅在失败时读取原始调用的编号，读取失败时保留原异常
                runCatching { call.request().apiId() }.getOrNull()?.let(error::attachApiId)
            }
        }
        if (diagnosticsEnabled) {
            val elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime)
            NetworkLogger.logRequest(call, response, result.exceptionOrNull(), elapsedMillis)
        }
        return result.getOrThrow()
    }

    private suspend fun <T> validateResponse(
        response: Response<ApiResponse<T>>,
        expectedStatus: Int?
    ): T? {
        val rawRequest = response.raw().request
        val server = rawRequest.tag(Server::class.java)
        if (server != null && server !== sessions.current.server) {
            response.errorBody()?.close()
            throw NetworkException(NetworkError.SERVER_CHANGED)
        }
        val status = response.code()
        if (!response.isSuccessful || (expectedStatus != null && status != expectedStatus)) {
            val error = NetworkException.Http(status, readErrorMessage(response.errorBody()))
            if (status == 401 && server?.requiresToken(rawRequest.url) == true) {
                rawRequest.apiId()?.let(error::attachApiId)
                rawRequest.tag(Session::class.java)
                    ?.let { sessions.invalidateSession(it, error.userMessage) }
            }
            throw error
        }
        val res = response.body() ?: throw NetworkException(NetworkError.INVALID_RESPONSE)
        if (res.code != BUSINESS_SUCCESS_CODE) {
            throw NetworkException.Business(res.code, res.message)
        }
        return res.data
    }
}
