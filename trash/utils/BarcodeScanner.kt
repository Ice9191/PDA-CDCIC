class BarcodeScanner @Inject constructor(
    @param:ApplicationContext private val context:Context
) {
    suspend fun scan(onStarted: ()-> Unit): String? = withTimeoutOrNull(timeout = 5_000L.milliseconds) {
        callbackFlow {
            val scanner = try {
                ScannerFactory.getScanner(context, false)
            } catch (failure: LinkageError) {
                throw IllegalStateException("当前设备不支持东集光学扫描 SDK", failure)
            }
            check(scanner.open()) {"无法打开光学扫码头"}
            try {
                scanner.setDecodeInfoCallBack {result ->
                    val code = result?.barcode?.trim().orEmpty()
                    if (code.isNotEmpty()) trySend(code)
                }
            }
        }
    }
}