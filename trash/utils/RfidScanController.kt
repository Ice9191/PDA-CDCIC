class RfidScanController (
    private val scope: CoroutineScope,
    private val rfidScanner: RfidScanner,
    private val rfidScanSound: RfidScanSound,
    private val findRfidByEpcL suspend (String) -> String?,
    private val onRfidMatched: (Boolean) -> Unit,
    private val onError: (String) -> Unit
)