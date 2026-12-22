# PDA-CDCIC 开发规范

适用于本项目的编码、修改和审查。已确认的规则无需反复询问。用户明确调整选型或规则时，按最新要求执行。

## 1. 开始任务

- 多步骤任务先简述计划和验证方式。需求有歧义或缺少关键信息时，说明具体问题、可选方案和影响，等用户确认后再实现相关部分。
- 不要增加未要求的功能、抽象、依赖或配置。
- 只改任务涉及的内容，保留用户已有修改。只清理由本次修改造成的无用代码，不顺手重构或格式化无关文件。

### 业务依据

1. 日常开发以用户已确认的业务流程和当前需求为准，无需重复核对《工器具库系统文档v2.docx》。仅在用户要求核对时，同时检查正文、流程图、状态图和页面示意等内嵌图片，记录图文冲突并向用户确认。
2. 未明确的字段先参考现有代码。仍无法确定时标记 `TODO: 字段未确定`，不猜测数据库列名、接口字段或类型。
3. `docs/工器具库对接-接口文档.md` 描述生产管控装置与工器具库系统之间的接口，可参考编码、命名、枚举、时间、空值、分页与查询示例。PDA 登录、拣选、上架、归还、盘点、好坏件变更及额外查询条件等未覆盖内容须与后端确认，禁止推测接口路径和字段。

文档路径为 `D:\Cache\xwechat_files\wxid_8hqhdb6yab4x22_974e\msg\file\2026-11\工器具库系统文档v2.docx`

## 2. 技术栈与目录

统一采用以下选型，除非用户明确调整。

| 类别 | 统一选型 |
| --- | --- |
| 语言 | Kotlin |
| UI | Jetpack Compose + Material 3 |
| 架构 | MVVM-Repository + Clean Architecture |
| 架构组件 | ViewModel、Navigation Compose |
| 异步 | Kotlin Coroutines + Flow |
| 依赖注入 | Hilt |
| 网络 | Retrofit + OkHttp + Kotlinx Serialization |
| 图片加载 | Coil |
| 本地数据库 | Room |
| 键值存储 | DataStore |
| 构建 | Kotlin DSL + Gradle Version Catalog |

项目只有一个 Gradle 模块 `:app`。业务模块是 `app/src/main/java/com/hxb/myandroidapp_1021/` 下的 Kotlin 包。应用入口为 `MyApplication.kt` 和 `MainActivity.kt`。

```text
feature/<业务>/
├── data/
│   ├── local/          按需创建，主要存放本地参数配置及其读写实现
│   ├── model/          Data 层所有数据模型，包括网络请求、响应和本地存储模型
│   ├── repository/     Repository 实现与模拟数据
│   └── remote/         Retrofit 接口声明
├── domain/
│   ├── model/          业务模型
│   ├── enums/          业务枚举
│   ├── repository/     Repository 接口
│   └── usecase/        业务用例
└── presentation/
    ├── list/           列表页示例
    └── scan/           扫描页示例
```

| 位置 | 职责 |
| --- | --- |
| `core/network`、`core/session` | 通用网络、登录会话和可选的 Token 加密存储 |
| `core/rfid`、`core/scanner` | 超高频 RFID、二维码和条形码设备抽象与实现 |
| `core/ui` | `theme/` 管理主题、配色与字体，`components/` 存放封装组件，`common/` 存放共享 UI 能力 |
| `di/RepositoryModule.kt` | 集中配置 Hilt。用 `@Binds` 绑定接口与实现，用 `@Provides` 提供手动创建或按环境切换的依赖 |
| `navigation/` | 类型安全路由、导航图、起始页面、跳转与返回 |
| 仓库根目录 | `docs/` 存放项目文档，`imgs/` 可存放提取的文档图片、截图和静态图片，`trash/` 暂存可能恢复的备选代码 |

应用级键值偏好使用 DataStore。实体按键、提示音和扫描协调优先复用现有设备封装。向只有 `.gitkeep` 的目录添加首个正式文件时，移除该占位文件。

## 3. 分层与数据流

依赖方向为 `presentation → domain ← data`。同一业务的多个页面共用一套分层，具体实现由 Hilt 装配。

| 位置 | 负责的工作 |
| --- | --- |
| Screen | 观察状态、绑定事件、处理生命周期和导航 |
| Content | 布局与组件组合，不直接依赖 ViewModel、Repository 或 UseCase |
| ViewModel | 管理业务状态，暴露只读 `StateFlow`，协调异步任务。简单查询可以直接调用 Repository 接口 |
| Model | 仅根据自身属性和嵌套数据计算，例如根据明细汇总订单状态 |
| UseCase | 处理外部业务输入、协调独立业务对象或调用 Repository 执行业务操作，例如根据本次扫描的 RFID 更新订单 |
| Repository | 在领域层定义接口，在数据层实现数据读取、提交和存储 |

**单向数据流（UDF）** 页面内部由 Screen 向 Content、Content 向组件传递状态，用户事件通过回调上报。允许无业务参数的导航、返回和完成回调。

**导航** 使用 Navigation Compose 类型安全路由。禁止通过路由或页面入口传递复杂业务对象或集合。

- **独立页面** 可通过路由携带单号、主键 ID 等轻量唯一标识，支持扫码直达。目标页使用自己的 ViewModel，通过 `SavedStateHandle` 读取标识并从 Repository 获取数据。页面出栈后释放该页面的状态。
- **多步草稿流程** 使用嵌套导航图 `navigation<FlowGraph>`，在子图作用域内共享 ViewModel，集中保存未提交的草稿。

## 4. 模型与枚举

**命名适用范围** 本节的模型与枚举命名规则及第 5 节的 UiState 命名规则仅适用于 `feature/` 目录。其他目录（包括 `core/`）按实际职责命名，不使用这套 `M`、`MR`、`MD`、`E` 前缀规则。

**Core 数据模型的存放与可见性** `core/` 下仅供一个 Kotlin 文件使用的数据模型，直接定义在使用它的文件中，必须使用 `private` 修饰，无需在 `model/` 目录下单独建文件。例如 `HttpClient.kt` 中的 `private data class ErrorBody`。

业务模型须明确表达后端需要提供、接收或保存的字段。页面临时状态、筛选草稿和展示配置与业务模型分开。

| 目录 | 文件与命名 |
| --- | --- |
| `data/model/` | 业务模块 `data/` 下的所有数据模型统一放在此处，包括请求、响应、嵌套明细及本地存储模型。请求模型以 `MR` 开头，如 `MRPickingQuery.kt`。响应模型以 `MD` 开头，如 `MDPickingOrder.kt` |
| `domain/model/` | 存放业务模型，如 `MPickingOrder.kt`。Domain 不依赖 Data 层模型 |
| `domain/enums/` | 业务枚举独立存放，每个 `enum class` 一个文件，类名以大写 `E` 开头，文件名与类名一致，如 `EPickingStatus.kt` |
| `core/ui/common/` | 仅放实际被至少两个业务模块使用的展示数据模型。禁止引用废弃的 `data/models` |

`data/model/` 和 `domain/model/` 统一按职责拆分，每个文件一个主要 `data class`。模型文件名与主类名一致，均以大写 `M` 开头。

### 构造字段的默认值

- **Data 与 Domain 模型** 所有构造字段一律不设默认值，包括状态枚举、集合和可空字段。创建对象时必须显式传值，Mock 和 Preview 也遵守此规则。
- **序列化兼容性** 区分字段缺失与显式传入 `null`。接口或存储格式要求省略请求字段、兼容缺失字段时，先核对契约和序列化行为。若与无默认值规则冲突，说明影响并向用户确认处理方式。不得擅自用空字符串、零或空集合掩盖缺失数据。
- **UiState 模型** 页面状态及页面专用展示模型的每个构造字段都必须提供合理的默认值，确保可以无参创建。尚未加载的业务对象可用可空属性并以 `null` 初始化。

### Data、Domain 与 UiState 共用的字段与计算规则

- 每个构造字段独占一行，行尾以 `// 中文业务含义` 说明，同一模型的注释按列对齐。派生属性在声明上方逐项添加中文注释。
- 计算函数和派生属性写在所属 `data class` 类体内，只使用自身属性及嵌套数据。模型文件禁止顶层函数和扩展函数，包括 `private` 函数。模型函数不接收外部业务参数，不依赖 Repository、ViewModel、其他页面的 UiState 或 Android Context。Domain 模型不得依赖任何 UiState。

## 5. 页面与封装组件

### 页面文件

多页面模块在 `presentation/` 下按页面划分子目录，包名与目录一致。单页面模块可直接使用 `presentation/`。

**每个页面目录只包含三个文件。** 以拣选列表为例：

| 文件 | 内容 |
| --- | --- |
| `PickingListScreen.kt` | 正式页面只声明 `PickingListScreen` 和 `PickingListContent` 两个 `@Composable` 函数 |
| `PickingListUiState.kt` | 主类 `MPickingListUiState` 和页面专用辅助模型，如 `MPickingListFilter` |
| `PickingListViewModel.kt` | 页面事件处理与状态管理 |

各页面的正式函数统一命名为 `<页面名>Screen` 和 `<页面名>Content`。文件统一命名为 `<页面名>Screen.kt`、`<页面名>UiState.kt` 和 `<页面名>ViewModel.kt`。

**UiState 命名与存放** 主类名为 `M<页面名>UiState`，文件名仍为 `<页面名>UiState.kt`，不加 `M` 前缀。筛选条件、展示项等辅助 `data class` 统一以大写 `M` 开头，写在同一个 `UiState.kt` 文件中，不另建文件。主类和辅助模型均遵守第 4 节的 UiState 默认值及共用规则。

**只有预览函数不计入两个正式页面函数。** 新增或修改页面时必须添加 `@Preview` 注解、预览函数及必要的导入。预览函数统一放在对应 `Screen.kt` 文件最下方。除此之外，禁止额外声明私有或公开的 Composable。

### 组件存放、命名与复用

- 所有封装组件（包括通用组件和业务专属组件）统一放在 `core/ui/components/` 下。按组件类型划分目录，目录名使用小写英文单数，例如 `button/`、`card/`、`dialog/`、`drawer/`、`list/`。不按业务模块或页面划分目录。
- **组件名必须准确表达实际功能或关键行为，让人从名称就能判断用途。** 通用组件按功能命名，例如 `FilterButton`。业务专属组件以业务名加功能名命名，例如 `PickingOrderCard`。避免仅靠编号区分组件。
- 每个文件只暴露一个组件，文件名与该组件函数名一致，禁止同名重载。
- **组件预览** `core/ui/components/` 及其子目录下的每个组件文件都必须在文件末尾添加一个带 `@Preview` 和 `@Composable` 的私有预览函数。预览函数不计入对外暴露的组件数量。
- 仅供当前文件使用的辅助组件必须声明为 `private`，不得声明为 `internal` 或公开组件。子组件需要被其他组件或页面跨文件调用时，必须按组件类型独立建文件，例如将 `OrderFilterRow` 中需要复用的筛选按钮提取到 `button/FilterButton.kt`。
- **组件依赖** `core/ui/components/` 下的组件不得直接依赖 `feature/` 下的业务类，包括 ViewModel、UiState、业务模型、枚举、Repository 和 UseCase。通过展示数据、泛型参数、公共展示模型和事件回调与页面交互。
- **组件职责** 组件负责展示、样式、布局和自身交互，可管理菜单展开等局部交互状态。业务状态由 ViewModel 管理，业务规则由 UseCase 和业务模型处理。
- **组件封装** 具有统一样式、固定交互行为或独立展示职责的控件应封装为组件。基础布局容器可直接使用 Compose 原生组件，例如 `Row`、`Column` 和 `Box`。
- **组件复用** 新增组件前必须检查已有实现。功能和交互一致时优先复用，存在合理差异时通过必要参数或 Compose 插槽组合。

### 界面行为

- **布局** 根据数据内容、数量及文本长度自适应。模拟数据也按真实接口的方式组织和渲染，避免固定条数或尺寸造成遮挡、溢出和错位。没有明确需求时不新增服务端布局协议或框架。
- **按钮** 普通、文字、图标和悬浮按钮统一使用 `RoundedCornerShape(4.dp)`，禁用胶囊形和圆形。仅 `ScrollToTopButton` 使用圆形悬浮按钮。
- **文案** `contentDescription` 一律用英文。独立的成功、失败和连接错误等消息统一用 `ToastNotification`，不直接用 `Text`。设计、预览和开发页面时，除非用户要求，不主动添加功能、操作、联动或配置说明，包括提示卡、气泡和 Toast。

### 输入焦点

所有可编辑输入框接入 `Modifier.inputFocusDismissal()`，复用 `core/ui/common/InputFocusDismissal.kt`。

- 主页面使用 `MainActivity` 根部的 `InputFocusDismissal`，禁止在 `Scaffold` 内容区嵌套同名容器覆盖 `LocalInputFocusOwner`。弹窗和抽屉等独立窗口在各自内容内部放置容器。
- 点击输入框外部（包括标题和空白处）清除焦点、收起键盘并保留输入值。按钮和列表项仍执行原动作。点击另一个输入框直接切换焦点并保持键盘显示。拖动滚动不算点击，框内编辑不受影响。

## 6. 接口、联调与设备

### 请求与响应

- 在对应的 Repository 方法内用 `httpClient.retrofit.create(...)` 创建业务 API，通过 `httpClient.request(...)` 发起请求。`expectedStatus` 按实际接口约定填写，接收后端响应的局部变量统一命名为 `res`。
- 所有 API（含登录）使用 `HttpClient.ApiResponse<T>`，包含 `code: Int`、`message: String? = null`、`data: T? = null`。HTTP 成功后，业务 `code = 0` 表示成功，非零表示失败。
- `data` 可为 `null` 或省略。`HttpClient.request()` 返回 `T?`，需要非空数据的调用方自行校验。
- 业务失败保留 `code` 和 `message`，将 `400`、`401`、`404`、`500`、`503` 的含义映射到 `HttpClient.NetworkError`。HTTP 或业务错误优先展示后端非空白 `message`，否则使用对应的前端文案。

### 现场排查

联调信息应能定位接口、实际请求地址、失败阶段及应检查的代码或后端配置。接口路径、请求与响应模型、业务调用和通用网络处理各有明确的修改位置。

- 记录接口标识、请求方法、脱敏目标地址、耗时及失败阶段。按实际情况保留 HTTP 状态码、业务码或可确认的响应字段。
- 区分地址配置、连接、超时、HTTP、业务、响应解析和字段校验失败。页面给出用户能理解的原因。
- 禁止记录账号、密码、Token、完整请求体或完整响应体。

### RFID

优先使用当前 PDA 厂商提供的 SDK 接口。当前设备支持对应的东集 SDK 接口时，优先使用该接口。

## 7. Kotlin 代码风格

**可读性始终是最高优先级，简洁性排在其次。** 写代码时先判断命名是否清楚、控制流是否直观、逻辑是否容易理解和验证，再考虑能否进一步简化。两者冲突时，选择更易读的写法。

- 当前项目只有一个 Gradle 模块 `:app`，不同业务包之间没有模块边界。除非用户明确要求，类、构造函数、属性、函数等声明一律不使用 `internal`。仅供当前文件使用的顶层声明和仅供类内部使用的成员用 `private`，公开声明省略 `public`。提交前检查所有 Kotlin 源码和构建脚本中的 `internal` 修饰符。
- ViewModel 中的模拟数据必须先由以 `mock` 开头的变量接收。
- 类型、注解和函数在文件顶部 `import`，正文用短名称。同名冲突使用明确的导入别名，不在正文穿插完整包名。
- 接口实现类命名为 `接口名 + Impl`，例如 `RfidScannerImpl`。跨模块复用的组件、函数和类按职责或关键行为命名，避免使用特定业务或页面名称。
- 泛型参数禁止显式使用 `Any` 或 `Any?` 作上界，包括 `where T : Any`。无需其他上界时直接写 `<T>`。
- 函数命名优先准确表达实际功能，让读者仅凭函数名就能判断它做什么。
- 函数声明只要有参数，就在 `(` 后换行，每个参数独占一行，`)` 另起一行。无参函数保留 `()`。
- 复杂函数简述目的、状态变化或必要约束。优先用一行 `//` 说清楚，避免复述代码。KDoc 必须采用多行格式，正文尽量一行。禁止普通块注释和单行 KDoc，不批量改写无关旧注释。
- 所有注释（含行尾注释和 KDoc）统一不以句号（`。` 或 `.`）结尾。

```kotlin
// 单行注释

/**
 * 文档注释
 */
```

## 8. 验证与测试

优先使用 pda-kit，`root` 传当前项目根目录。工具不可用或仓库为非 Gradle 工程时，回退普通命令。

| 任务 | 操作 |
| --- | --- |
| 查读 | 先用 `outline` 查看声明，再定点读取 |
| 编译 | 用 `build` 按需编译，优先看错误行，无需每次编辑后都运行 |
| 静态检查 | 用 `convention_audit` 检查规范 |

非测试阶段，代码修改完成后执行编译和适当的静态检查，说明未执行的验证。用户自行测试，不主动新增单元测试类。

仅在用户明确进入测试阶段后按模块新增测试类，默认放在 `app/src/androidTest`，一个模块一个文件。

- 新增测试类统一使用 `TestDemo.kt` 的 `DEMO_PAUSE_MS`、`slowClick`、`slowType` 和 `slowPressBack`。默认暂停 1500 ms，运行参数 `demoPauseMs` 可调整，设为 `0` 关闭慢放。
- 需立即断言瞬时状态时用 `clickNow()`。禁止自行调用 `Thread.sleep`，禁止直接调用 `performClick`、`performTextInput` 或 `Espresso.pressBackUnconditionally`。
