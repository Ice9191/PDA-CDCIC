package com.hxb.myandroidapp_1021.feature.serverconfig.data.repository

import com.hxb.myandroidapp_1021.core.network.HttpClient
import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.feature.serverconfig.data.remote.ServerConfigApi
import com.hxb.myandroidapp_1021.feature.serverconfig.domain.model.MServerConfig
import com.hxb.myandroidapp_1021.feature.serverconfig.domain.repository.ServerConfigRepository
import com.hxb.myandroidapp_1021.feedback.business.serverconfig.ServerConfigApiError
import com.hxb.myandroidapp_1021.feedback.error.NetworkError
import com.hxb.myandroidapp_1021.feedback.other.formatNetworkMessage
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.HttpUrl
import okhttp3.OkHttpClient

/**
 * 读写已保存的请求地址，并测试配置页当前输入的服务器
 */
@Singleton
class ServerConfigRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient
) : ServerConfigRepository {
    private val defaultConfig = MServerConfig(ipAddress = "192.168.8.87", port = "8080")

    // 配置页可在登录和保存之前检查草稿地址，探测独立于业务会话
    private val healthCheckClient = OkHttpClient.Builder()
        .callTimeout(5, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()

    override suspend fun loadConfig(): MServerConfig = httpClient.baseUrl?.let {
        MServerConfig(ipAddress = it.host, port = it.port.toString())
    } ?: defaultConfig

    override fun isValidAddress(config: MServerConfig): Boolean = config.toBaseUrl() != null

    override suspend fun testConnection(config: MServerConfig): String? {
        val baseUrl = config.toBaseUrl() ?: return formatNetworkMessage(NetworkError.BAD_REQUEST)
        val api = httpClient.createRetrofit(baseUrl, healthCheckClient)
            .create(ServerConfigApi::class.java)
        return try {
            httpClient.request(api.checkHealth(), expectedStatus = 200) { healthy ->
                when (healthy) {
                    null -> throw NetworkException(ServerConfigApiError.HEALTH_DATA_NULL)
                    false -> throw NetworkException(
                        type = NetworkError.SERVICE_UNAVAILABLE,
                        serverMessage = "服务器暂时不可用",
                        apiError = ServerConfigApiError.HEALTH_UNAVAILABLE
                    )

                    true -> Unit
                }
            }
            null
        } catch (error: NetworkException) {
            error.userMessage
        }
    }

    override suspend fun saveConfig(config: MServerConfig): Boolean {
        val baseUrl = config.toBaseUrl() ?: return false
        httpClient.saveConfiguredBaseUrl(baseUrl)
        return httpClient.baseUrl == baseUrl
    }

    private fun MServerConfig.toBaseUrl(): HttpUrl? {
        val portNumber = port.trim().toIntOrNull()?.takeIf { it in 1..65535 } ?: return null
        val url = try {
            HttpUrl.Builder().scheme("http").host(ipAddress.trim()).port(portNumber).build()
        } catch (_: IllegalArgumentException) {
            return null
        }
        val octets = url.host.split('.')
        val isIpv4 = octets.size == 4 && octets.all {
            it.toIntOrNull() in 0..255 && it.all(Char::isDigit)
        }
        return url.takeIf { isIpv4 || ':' in it.host }
    }
}
