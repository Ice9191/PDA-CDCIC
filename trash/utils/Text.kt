class Text{
    private val dispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob())
}

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val usernameError: Boolean = false,
    val passwordError: Boolean = false,
    val notificationMessage: String? = null,
    val notification: Int = 0,
    val user: LoginUser? = null
)

suspend fun restore(
    fixedBaseUrl: HttpUrl? = null
): RestoredSession = mutex.withlock {
    val snapshot = store.read()
    val baseUrl = fixedBaseUrl ?: snapshot.configuredBaseUrl?.toHttpUrlOrNull()

    val activeSession = restoreValidSession(
        baseUrl = baseUrl,
        storedSession = snapshot.session

    )
}