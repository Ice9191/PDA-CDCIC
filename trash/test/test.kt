/**
 * 实现一个「设备筛选」页面：顶部有两个输入框（关键词、设备编号）,
 * 下面是一排状态筛选按钮（全部 / 在线 / 离线 / 未知），再下面是设备列表。
 * 列表数据来自模拟接口，需要支持加载中、空数据、错误提示、清除筛选。
 */
@Composable
fun DeviceFilterPage() {
    var keyword by remember { mutableStateOf("") }
    var deviceNumber by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("全部") }
    var deviceList by remember { mutableStateOf(emptyList<Device>()) }
    var isLoading by remember {mutableStateOf(false)}

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        TopAppBar(
            title = "设备筛选",
            onBackClick = {},
            onHomeClick = {},
            onConfigClick = {},
            onLogoutClick = {},
            modifier = Modifier.fillMaxWidth()
        ){
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ){
                Text("关键词")
                TextField(
                    value = keyword,
                    onValueChange = {}
                )
            }
        }
    }
}