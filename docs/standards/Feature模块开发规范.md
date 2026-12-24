# Feature 模块开发规范

适用于 `feature/` 下业务模块的开发、修改和审查。项目通用规则见 [根目录 AGENTS.md](../../AGENTS.md)。下文以拣选业务为例，其他业务沿用相同职责划分，字段和接口以各自已确认的契约为准。

## 1. 模块目录

一个业务对应一个 Kotlin 包，同一业务的多个页面共用一套 Data 和 Domain。目录名使用小写英文，包名和目录一致。按需创建目录，公共能力按职责放入 `core/`，不在业务包里另建 `components/`、`common/` 或 `utils/` 存放公共实现。

```text
feature/picking/
├── data/
│   ├── local/          按需创建，负责本地读写
│   ├── model/          MRPickingQuery.kt、MDPickingOrder.kt、MDPickingDetail.kt
│   ├── remote/         PickingApi.kt
│   └── repository/     PickingRepositoryImpl.kt
├── domain/
│   ├── enums/          EPickingStatus.kt、EPickingDetailStatus.kt
│   ├── model/          MPickingOrder.kt、MPickingDetail.kt、MPickingPage.kt
│   ├── repository/     PickingRepository.kt
│   └── usecase/        MatchPickingRfidUseCase.kt、SubmitPickingUseCase.kt
└── presentation/
    ├── list/
    │   ├── PickingListScreen.kt
    │   ├── PickingListUiState.kt
    │   └── PickingListViewModel.kt
    └── scan/
        ├── PickingScanScreen.kt
        ├── PickingScanUiState.kt
        └── PickingScanViewModel.kt
```

## 2. 分层与数据流

依赖方向为 `presentation → domain ← data`。Domain 不引用 Data 或 Presentation，Presentation 通过领域接口访问数据。Hilt 负责装配具体实现。

| 业务场景                         | 归属           | 判断依据                   |
|----------------------------------|----------------|----------------------------|
| 汇总已拣选数、待拣选数           | Domain Model   | 只读取订单自身及其明细     |
| 根据本次 RFID 和已读行匹配明细   | UseCase        | 需要外部业务输入           |
| 组织本批次数据并提交拣选         | UseCase        | 协调业务操作与 Repository  |
| 查询订单、提交关单               | Repository     | 定义业务可用的数据操作     |
| 调用接口、转换响应               | RepositoryImpl | 涉及具体数据来源和格式     |
| 管理筛选草稿、选中单据和提交状态 | ViewModel      | 响应用户事件，协调异步任务 |
| 生成展示字段、派生当前选中项     | UiState        | 从当前页面状态计算         |
| 观察状态、处理设备生命周期和导航 | Screen         | 依赖页面生命周期           |
| 排列卡片、维护滚动位置           | Content        | 只涉及布局与局部展示       |

页面遵循单向数据流（UDF）。状态由 Screen 传给 Content，再传给组件。事件通过回调逐层上报。返回、完成等操作允许使用无业务参数的回调。

## 3. 文件与类命名

`M`、`MR`、`MD`、`E` 前缀仅适用于 `feature/`。下表中的页面名包含业务名，例如 `PickingList`。除 UiState 文件及其辅助模型外，文件名与主要声明同名。

| 类型                       | 命名规则                                           | 示例                                               |
|----------------------------|----------------------------------------------------|----------------------------------------------------|
| Data 请求、响应            | `MR业务名用途`、`MD业务名用途`                     | `MRPickingQuery`、`MDPickingOrder`                 |
| Data 本地模型、Domain 模型 | 以 `M` 开头                                        | `MPickingOrder`                                    |
| 业务枚举                   | `E业务名用途`                                      | `EPickingStatus`                                   |
| API                        | `业务名Api`                                        | `PickingApi`                                       |
| 领域接口、数据实现         | `业务名Repository`、`业务名RepositoryImpl`         | `PickingRepository`、`PickingRepositoryImpl`       |
| 业务用例                   | 动作开头，`UseCase` 结尾                           | `MatchPickingRfidUseCase`                          |
| 页面、内容                 | `页面名Screen`、`页面名Content`                    | `PickingListScreen`、`PickingListContent`          |
| 页面状态                   | 文件为 `页面名UiState.kt`，主类为 `M页面名UiState` | `PickingListUiState.kt` 中的 `MPickingListUiState` |
| 页面辅助模型               | 以 `M` 开头                                        | `MPickingListFilter`                               |
| 页面状态管理               | `页面名ViewModel`                                  | `PickingListViewModel`                             |

## 4. 模型与枚举

业务模型明确表达后端需要提供、接收或保存的字段。临时选中状态、筛选草稿、本次读签状态和展示配置放入页面状态。

`data/model/` 和 `domain/model/` 按职责拆分，每个文件一个主要 `data class`。业务枚举放在 `domain/enums/`，每个 `enum class` 独占一个文件。枚举成员使用大写下划线命名，页面和 ViewModel 不重复定义业务状态值。

### 构造字段的默认值

- **Data 与 Domain 模型** 默认要求所有构造字段显式赋值，包括状态枚举、集合和可空字段。Domain 模型不得设置构造默认值。Mock 和 Preview 也遵守此规则。
- **网络 DTO 的兼容例外** 仅直接参与 JSON 收发的请求、响应及嵌套 DTO 可保留现有接口兼容所需的构造默认值，例如省略未填写的筛选条件或兼容响应缺失的可选字段。重构时核对字段名、类型、缺失与显式 `null` 的处理以及实际序列化配置，确保请求和响应行为不变。已确认的兼容行为无需重复询问。契约不明确或需要改变收发行为时先确认，禁止擅自用空字符串、零或空集合掩盖缺失数据。
- **UiState 模型** 页面状态及页面专用展示模型的每个构造字段都必须提供合理的默认值，确保可以无参创建。尚未加载的业务对象可用可空属性并以 `null` 初始化。

### Data、Domain 与 UiState 共用的字段与计算规则

- 每个构造字段独占一行，行尾以 `// 中文业务含义` 说明，同一模型的注释按列对齐。派生属性在声明上方逐项添加中文注释。
- 计算函数和派生属性写在所属 `data class` 类体内，只使用自身属性及嵌套数据。模型文件禁止顶层函数和扩展函数，包括 `private` 函数。模型函数不接收外部业务参数，不依赖 Repository、ViewModel、其他页面的 UiState 或 Android Context。Domain 模型不得依赖任何 UiState。

```kotlin
@Serializable
data class MRPickingQuery(
    val keyword: String?,      // 搜索关键词
    val status: String?,       // 单据状态
    val workGroup: String?,    // 工班
    val beginDate: String?,    // 开始日期
    val endDate: String?,      // 结束日期
    val pageNo: Int,           // 当前页码
    val pageSize: Int          // 每页数量
)
```

## 5. Data 数据层

- **model** 集中存放请求、响应、嵌套明细和本地存储模型。网络模型使用 `@Serializable`。
- **remote** 原则上每个业务集中使用一个 Retrofit API 文件。接口只声明请求和响应，使用 Data 模型及项目公共响应、分页结构，不处理业务逻辑或界面提示。
- **local** 按需实现 DataStore 或 Room 读写，通过 Repository 对外提供访问能力。
- **repository** 实现 Domain 接口。模拟数据也由数据层提供，不将 Retrofit 类型或 Data 模型暴露给上层。

RepositoryImpl 的网络调用顺序为接收领域参数、构建请求、发起请求、校验响应、转换模型、返回领域数据。请求写法和错误映射遵循 [项目通用网络规则](网络接口开发规范.md#请求与响应)。模型转换函数放在实现类内部并声明为 `private`，例如 `private fun MDPickingOrder.toDomain(): MPickingOrder`。不吞掉异常。

## 6. Domain 领域层

- **model** 只处理模型自身计算。例如 `MPickingOrder.pendingCount` 通过明细的 `EPickingDetailStatus.UNPICKED` 统计待拣选数。
- **repository** 只定义数据访问接口。异步访问使用 `suspend` 或 `Flow`，参数和结果使用基础类型、业务枚举或领域模型及其集合。简单查询允许 ViewModel 直接调用接口。
- **usecase** 每个用例负责一个独立业务操作。使用 `operator fun invoke()` 作为入口，异步操作加 `suspend`。通过构造函数接收依赖，不引用 Compose、ViewModel 或 UiState。避免为单纯转发参数创建用例。

例如 `loadScanOrder(orderNo)` 是单据查询。`MatchPickingRfidUseCase` 要结合单据、本次 RFID 和已读行找出可匹配明细。`SubmitPickingUseCase` 负责将本批次数据组织成业务请求并提交。

## 7. Presentation 表现层

单页面业务可直接使用 `presentation/`，多页面业务按页面建立子目录。每个页面目录只包含以下三个文件。

### Screen.kt

只声明 `<页面名>Screen` 和 `<页面名>Content` 两个正式 Composable。除此之外仅允许预览函数。新增或修改页面时，在文件末尾添加带 `@Preview` 和 `@Composable` 的预览函数及必要导入。

- Screen 使用 `collectAsStateWithLifecycle()` 观察状态，绑定事件、弹窗、抽屉和导航回调，处理页面与设备监听的生命周期。
- Content 接收 UiState 和事件回调，组合布局和组件。允许管理滚动位置等局部展示状态。不得直接持有 ViewModel、Repository、UseCase、NavController、API 或 RFID 设备实例。

### UiState.kt

主状态与本页专用的筛选条件、展示项等辅助 `data class` 写在同一文件，均遵守第 4 节。派生值直接从现有状态计算，不发起请求或修改外部状态。

### ViewModel.kt

- 使用 `@HiltViewModel` 和构造函数注入。通过 `viewModelScope` 协调异步任务，业务操作按第 2 节分工。
- 内部使用 `MutableStateFlow`，通过 `update { it.copy(...) }` 更新不可变状态。对外仅暴露只读 `StateFlow`。组合多个状态源时可以使用 `combine` 和 `stateIn`。
- 禁止直接创建 Retrofit API、依赖 Data 模型或持有其他页面的 ViewModel。ViewModel 中的模拟数据必须先由以 `mock` 开头的变量接收。

## 8. 页面导航

每个 `feature/<业务包>/` 在 `navigation/graph/` 下对应且仅对应一个 `<业务名>Graph.kt`，单页面业务也遵守此规则。文件通过同名小驼峰的 `NavGraphBuilder` 扩展函数注册本业务的全部页面，配置页面回调和 ViewModel 作用域。例如 `feature/returns/` 对应 `ReturnsGraph.kt` 和 `returnsGraph()`。新增业务时同步创建文件并在 `AppNavHost.kt` 中调用注册函数。

- `AppNavHost.kt` 管理登录会话与返回栈、起始页面、全局转场和各业务的注册条件。
- `Routes.kt` 集中声明类型安全路由。
- `NavigationActions.kt` 提供安全跳转、返回、异步完成回调和提交结果的共享处理逻辑。各业务在自己的 Graph 中决定结果接收页、刷新动作和返回时机。
- `NavigationInputLock.kt` 负责转场期间的输入控制。

**导航** 使用 Navigation Compose 类型安全路由。禁止通过路由或页面入口传递复杂业务对象或集合。

- **独立页面** 可通过路由携带单号、主键 ID 等轻量唯一标识，支持扫码直达。目标页使用自己的 ViewModel，通过 `SavedStateHandle` 读取标识并从 Repository 获取数据。页面出栈后释放该页面的状态。
- **多步草稿流程** 使用嵌套导航图 `navigation<FlowGraph>`，在子图作用域内共享 ViewModel，集中保存未提交的草稿。

独立页面提交成功后通过导航结果通知来源页刷新，普通返回避免无必要的重查。草稿流程结束时随子图释放共享状态。

以扫描页为例，列表导航到 `PickingScan(orderNo)`，目标 ViewModel 读取 `savedStateHandle.toRoute<PickingScan>().orderNo`，再调用 `pickingRepository.loadScanOrder(orderNo)`。

## 9. 列表、搜索与分页

服务端分页优先复用 `PagedListController`、`PagedListState`、`PagedResult` 和 `PagedOrderList`。普通列表按需使用 `OrderList` 和 `PullToRefresh`。搜索、筛选统计优先复用 `OutlinedInputField` 和 `FilterCountBar`。

- 首次进入自动加载第一页，下拉刷新重查第一页，上拉加载下一页。使用业务唯一标识作为列表项的 `key`。
- 搜索复用公共控制器防抖。服务端分页查询要把搜索词和筛选条件传给后端，不能只过滤已加载的记录。
- 已应用条件与抽屉草稿分开保存。确认后从第一页重查，取消时保持已应用条件。搜索或筛选变化时清除失效选中项，防止操作隐藏的单据。
- 新查询生效后，旧请求结果不得覆盖新结果。

## 10. 扫描业务

涉及 RFID、二维码或条形码时，按[设备开发规范](设备开发规范.md)处理 SDK、监听、设备释放和批次保护。业务匹配按第 2 节分工。

## 11. 组件与依赖注入

组件存放、复用、预览、输入焦点和消息展示遵循 [项目 UI 规则](UI组件开发规范.md#组件存放命名与复用)。卡片、弹窗、抽屉等封装组件通过展示数据和回调接入页面，不在页面目录中额外建文件。

RepositoryImpl 和 UseCase 优先使用 `@Inject constructor`。按根目录的 Hilt 装配规则在 `di/RepositoryModule.kt` 注册业务接口。禁止在 ViewModel 中手动创建 RepositoryImpl，禁止在页面中手动实例化 ViewModel。

## 12. 请求结果与异常处理

列表加载、刷新、提交与协程取消时，按[网络接口开发规范](网络接口开发规范.md#请求结果与异常处理)更新页面状态。

## 13. 完成检查

- [ ] 目录、命名、模型默认值、字段注释和分层依赖符合第 1 至 6 节。
- [ ] 页面包含三个文件，预览可用，状态只读，路由参数和 ViewModel 作用域正确。
- [ ] 按业务涉及的功能检查分页重查、选中项、扫描启停及失败恢复。
- [ ] 已复用现有组件和设备能力，Hilt 绑定完整，无失效模拟逻辑。
- [ ] 按 [项目通用规则](../../AGENTS.md) 归档确认无用的代码，按[测试与验证规范](测试与验证规范.md)完成检查。
