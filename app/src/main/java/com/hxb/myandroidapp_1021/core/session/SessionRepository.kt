package com.hxb.myandroidapp_1021.core.session

import com.hxb.myandroidapp_1021.core.session.model.ActiveSession
import com.hxb.myandroidapp_1021.core.session.model.RestoredSession
import com.hxb.myandroidapp_1021.core.session.model.StoredSession
import com.hxb.myandroidapp_1021.feedback.error.SessionError
import com.hxb.myandroidapp_1021.feedback.other.SessionException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Clock
import kotlin.time.Instant

@Singleton
class SessionRepository @Inject constructor(
    private val store: SessionStore,
    private val tokenCipher: TokenCipher
) {
    // 串行执行会话校验、凭证处理和本地读写
    private val sessionMutex = Mutex()

    suspend fun restore(
        fixedBaseUrl: HttpUrl? = null
    ): RestoredSession = sessionMutex.withLock {
        val snapshot = store.read()
        val baseUrl = fixedBaseUrl ?: snapshot.configuredBaseUrl?.toHttpUrlOrNull()
        val activeSession = restoreValidSession(baseUrl, snapshot.session)

        // 保留服务器配置，只清除无法恢复的凭证
        if (snapshot.session != null && activeSession == null) {
            store.update { it.copy(session = null) }
        }
        RestoredSession(baseUrl = baseUrl, session = activeSession)
    }

    suspend fun saveConfiguredBaseUrl(
        baseUrl: HttpUrl
    ) {
        sessionMutex.withLock {
            val address = baseUrl.toString()
            store.update { snapshot ->
                snapshot.copy(
                    configuredBaseUrl = address,
                    session = snapshot.session?.takeIf { it.baseUrl == address }
                )
            }
        }
    }

    // 只保存当前服务器的登录结果，防止切换地址后写入旧服务器的凭证
    suspend fun saveSession(
        baseUrl: HttpUrl,
        token: String,
        expiresAt: String,
        fixedBaseUrl: HttpUrl? = null
    ): ActiveSession = sessionMutex.withLock {
        if (token.isBlank()) throw SessionException(SessionError.EMPTY_TOKEN)
        val expirationTime = try {
            Instant.parse(expiresAt)
        } catch (error: IllegalArgumentException) {
            throw SessionException(SessionError.INVALID_EXPIRES_AT, error)
        }
        if (expirationTime <= Clock.System.now()) throw SessionException(SessionError.EXPIRED_TOKEN)
        val currentBaseUrl = fixedBaseUrl ?: store.read().configuredBaseUrl?.toHttpUrlOrNull()
        if (baseUrl != currentBaseUrl) throw SessionException(SessionError.SERVER_CHANGED)

        val encryptedToken = withContext(Dispatchers.IO) {
            tokenCipher.encrypt(token, sessionMetadata(baseUrl, expirationTime))
        }
        val storedSession = StoredSession(
            baseUrl = baseUrl.toString(),
            encryptedToken = encryptedToken,
            expiresAt = expirationTime.toString()
        )
        store.update { it.copy(session = storedSession) }

        ActiveSession(
            baseUrl = baseUrl,
            token = token,
            expiresAt = expirationTime,
            encryptedToken = encryptedToken
        )
    }

    // 主动退出时直接清除，收到 401 时只清除发起请求时的会话
    suspend fun clearSession(
        expectedSession: ActiveSession? = null
    ) {
        sessionMutex.withLock {
            store.update { snapshot ->
                val shouldClear = expectedSession == null ||
                        snapshot.session?.encryptedToken == expectedSession.encryptedToken
                if (shouldClear) snapshot.copy(session = null) else snapshot
            }
        }
    }

    private suspend fun restoreValidSession(
        baseUrl: HttpUrl?,
        storedSession: StoredSession?
    ): ActiveSession? {
        if (baseUrl == null || storedSession == null) return null
        if (storedSession.baseUrl != baseUrl.toString()) return null

        val expiresAt = Instant.parseOrNull(storedSession.expiresAt) ?: return null
        if (expiresAt <= Clock.System.now()) return null

        val token = withContext(Dispatchers.IO) {
            tokenCipher.decrypt(storedSession.encryptedToken, sessionMetadata(baseUrl, expiresAt))
        }
        // 解密期间凭证可能过期
        if (token.isNullOrBlank() || expiresAt <= Clock.System.now()) return null

        return ActiveSession(
            baseUrl = baseUrl,
            token = token,
            expiresAt = expiresAt,
            encryptedToken = storedSession.encryptedToken
        )
    }

    // 保存和恢复时必须使用相同的地址、换行符和到期时间格式
    private fun sessionMetadata(
        baseUrl: HttpUrl,
        expiresAt: Instant
    ): ByteArray = "$baseUrl\n$expiresAt".encodeToByteArray()
}
