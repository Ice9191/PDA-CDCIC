package com.hxb.myandroidapp_1021.core.network

import com.hxb.myandroidapp_1021.core.network.exception.NetworkException
import com.hxb.myandroidapp_1021.core.network.model.LoginState
import com.hxb.myandroidapp_1021.core.session.SessionRepository
import com.hxb.myandroidapp_1021.core.session.model.ActiveSession
import com.hxb.myandroidapp_1021.feedback.error.NetworkError
import com.hxb.myandroidapp_1021.feedback.other.SessionException
import com.hxb.myandroidapp_1021.feedback.other.StorageException
import com.hxb.myandroidapp_1021.feedback.other.formatNetworkMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import retrofit2.Retrofit

/**
 * 当前连接哪台服务器、谁已登录、Token 是什么
 */
class NetworkSessionManager(
    private val sessionRepository: SessionRepository,
    private val fixedBaseUrl: HttpUrl?,
    private val createRetrofit: (Server) -> Retrofit
) {
    // 每次切换服务器或替换会话都会创建新实例，按引用判断旧请求是否仍有效
    inner class Server(val baseUrl: HttpUrl) {
        private val loginPath = "${baseUrl.encodedPath}login"

        val retrofit: Retrofit = createRetrofit(this)

        fun requiresToken(
            url: HttpUrl
        ): Boolean =
            url.encodedPath != loginPath && url.scheme == baseUrl.scheme &&
                    url.host == baseUrl.host && url.port == baseUrl.port
    }

    class Session(
        val server: Server? = null,
        val credentials: ActiveSession? = null,
        val isRestoring: Boolean = false,
        val loginRequiredMessage: String? = null
    ) {
        val token: String? get() = credentials?.token
    }

    private val sessionChanges = Mutex()
    private val session = MutableStateFlow(
        Session(server = fixedBaseUrl?.let { Server(it) }, isRestoring = true)
    )

    val current: Session
        get() = session.value

    val loginState = session.map { state ->
        LoginState(
            isRestoring = state.isRestoring,
            isSignedIn = state.credentials != null,
            message = state.loginRequiredMessage
        )
    }.distinctUntilChanged()

    // 切换服务器时同时丢弃旧凭证
    private fun switchServer(
        baseUrl: HttpUrl
    ) {
        session.update { currentSession ->
            if (currentSession.server?.baseUrl == baseUrl) return@update currentSession
            Session(
                server = Server(baseUrl),
                loginRequiredMessage = if (currentSession.token != null) {
                    formatNetworkMessage(NetworkError.SERVER_CHANGED)
                } else {
                    currentSession.loginRequiredMessage
                }
            )
        }
    }

    suspend fun restoreSession() = sessionChanges.withLock {
        val current = session.value
        if (!current.isRestoring) return@withLock
        session.value = try {
            val restored = accessSessionStore { sessionRepository.restore(fixedBaseUrl) }
            Session(
                server = current.server ?: restored.baseUrl?.let { Server(it) },
                credentials = restored.session
            )
        } catch (error: NetworkException) {
            Session(server = current.server, loginRequiredMessage = error.userMessage)
        }
    }

    suspend fun saveConfiguredBaseUrl(
        baseUrl: HttpUrl
    ) = sessionChanges.withLock {
        if (fixedBaseUrl != null) return@withLock
        withContext(NonCancellable) {
            accessSessionStore { sessionRepository.saveConfiguredBaseUrl(baseUrl) }
            switchServer(baseUrl)
        }
    }

    suspend fun saveSession(
        retrofit: Retrofit,
        token: String,
        expiresAt: String
    ) =
        sessionChanges.withLock {
            val server = session.value.server
            if (server?.retrofit !== retrofit) throw NetworkException(NetworkError.SERVER_CHANGED)
            withContext(NonCancellable) {
                val credentials = accessSessionStore {
                    sessionRepository.saveSession(server.baseUrl, token, expiresAt, fixedBaseUrl)
                }
                session.value = Session(server = server, credentials = credentials)
            }
        }

    suspend fun clearToken() = sessionChanges.withLock {
        withContext(NonCancellable) {
            accessSessionStore { sessionRepository.clearSession() }
            session.value = Session(server = session.value.server)
        }
    }

    // 旧请求的 401 不能清除重新登录后创建的会话
    suspend fun invalidateSession(
        requestSession: Session,
        message: String
    ) =
        sessionChanges.withLock {
            if (requestSession !== session.value) return@withLock
            val credentials = requestSession.credentials ?: return@withLock
            withContext(NonCancellable) {
                try {
                    accessSessionStore { sessionRepository.clearSession(credentials) }
                } catch (_: NetworkException) {
                    // 服务端已拒绝凭证，本地写入失败时仍结束内存会话
                }
                requireLogin(requestSession, message)
            }
        }

    private suspend fun <T> accessSessionStore(
        action: suspend () -> T
    ): T {
        return try {
            action()
        } catch (error: CancellationException) {
            throw error
        } catch (error: SessionException) {
            throw NetworkException(
                type = NetworkError.SESSION_STORAGE_FAILURE,
                serverMessage = error.error.userMessage,
                cause = error,
                sourceCode = error.error.code
            )
        } catch (error: StorageException) {
            throw NetworkException(
                type = NetworkError.SESSION_STORAGE_FAILURE,
                serverMessage = error.error.userMessage,
                cause = error,
                sourceCode = error.error.code
            )
        } catch (error: Exception) {
            // 抛出时保留原始 cause，不在此处重复输出警告日志
            throw NetworkException(NetworkError.SESSION_STORAGE_FAILURE, cause = error)
        }
    }

    fun requireLogin(
        currentSession: Session,
        message: String
    ) {
        if (currentSession.loginRequiredMessage == null) {
            session.compareAndSet(
                currentSession,
                Session(server = currentSession.server, loginRequiredMessage = message)
            )
        }
    }
}
