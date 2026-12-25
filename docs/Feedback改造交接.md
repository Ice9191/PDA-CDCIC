# PDA-CDCIC · Feedback 统一反馈管理交接

**当前代码侧 Feedback 统一改造已全部完成并编译通过。** 剩余工作主要是真机联调、业务待确认项（见上线风险检查报告 R02/R03/R04 等）以及按需重刷 560 行存量快照清单。

## 1. 接手前先确认工作区

- 本机项目 `D:\dev\PDA-CDCIC`，分支 `dev`，交接基线 HEAD 为 `2ab1558`。源码根目录为 `app/src/main/java/com/hxb/myandroidapp_1021/`，下文 Kotlin 路径相对此目录。项目只有一个 Gradle 模块 `:app`。
- **成果包含大量未提交、未跟踪和已暂存的变更。** 请直接打开同一工作区。禁止用 restore、reset、clean 覆盖或清理已有成果。
- 先读 [AGENTS.md](../AGENTS.md)（含“注释中禁止使用 `[]`”规则）、[Feedback管理开发规范](standards/Feedback管理开发规范.md) 和 [测试与验证规范](standards/测试与验证规范.md)。
- [错误与提示清单](standards/错误与提示清单.md) 是 `2ab1558` 改造前快照；[上线风险检查报告](standards/上线风险检查报告.md) 已标注各项代码处理状态，查实际行为以源码为准。

## 2. 已确认的规则

1. **普通反馈不编号，异常错误按来源编号。** 普通反馈用 Kotlin `object`，固定文案用 `const val`，动态文案用返回 `String` 的函数，调用传命名参数。
2. 每个有用户可见反馈的页面对应 `feedback/business/<业务包>/<页面名>Feedback.kt`；Screen 和 ViewModel 不直接引用 `feedback/shared/`。公共组件不依赖具体业务页面。
3. 异常不得直显未知异常原文、类名或堆栈；保留 `CancellationException` 传播、提交锁恢复、输入草稿和原有业务判定。
4. 仅保留 `HttpClient` → `NetworkLogger.logRequest` 网络接口日志，其余非网络日志已全部移除。
5. Kotlin 注释禁止使用 `[]`（含 KDoc 引用链接）和句号结尾，禁止使用 `internal` 修饰符。被替代旧文件移至根目录 `trash/`。

## 3. 已完成并编译核对的源码

### 3.1 错误层（`feedback/error/`、`feedback/other/`）

| 范围 | 文件与编号 | 关键实现 |
|---|---|---|
| 网络 | `NetworkError.kt`（`NET-001`～`NET-014`） | 12 个 API 文件、35 个方法绑定 `API-001`～`API-035`；`NetworkException` 支持 `apiError` 和可选 `sourceCode` |
| 接口响应 | `ApiError.kt` + 12 个业务 `*ApiError.kt`（含 `SERVERCONFIG-API-002` 健康检查不可用） | 共 68 个来源编号；Repository 抛 `NetworkException(业务ApiError)` |
| 业务校验 | `ServiceError.kt`、`ServiceException.kt` + 4 个 `*ServiceError.kt` | 4 个提交 UseCase 6 处 `require` 已替换，4 个 ViewModel 均已捕获并恢复状态 |
| RFID | `RfidError.kt`（`RFID-ERR-001`～`011`）、`RfidException.kt` | `RfidScannerImpl`、`RfidScanKeyListener`、`RfidScanController`、`RfidScanSound` 全部收敛，移除 7 处 `Log`；释放/注销异常静默避免覆盖主错误 |
| 光学扫码 | `ScannerError.kt`（`SCANNER-ERR-001`～`003`）、`ScannerException.kt` | `BarcodeScanner` 抛 `ScannerException`；`PutawayConfirmViewModel`、`OtherPutawayScanViewModel`、`ReturnScanViewModel` 均显式捕获并展示编号 |
| 会话 | `SessionError.kt`（`AUTH-ERR-001`～`005`）、`SessionException.kt` | `SessionRepository`、`TokenCipher` 分类抛错；`decrypt` 仍对坏密文/填充失败返回 `null` 降级 |
| 存储 | `StorageError.kt`（`STORAGE-ERR-001`～`004`）、`StorageException.kt` | `SessionStore`、`ScanConfigStore` 读写 `IOException` 分类抛错；`NetworkSessionManager` 移除 `Log.w` 并透传具体 `sourceCode`；`RfidScanController` 与 `ScanConfigViewModel` 显式捕获 `StorageException` |
| 展示组合 | `FeedbackNotification.kt` | 支持 `formatNetworkMessage`（优先 `apiError` → `sourceCode` → `apiId / error.code` → `error.code`）、`formatServiceMessage`、`formatRfidMessage`、`formatScannerMessage`、`formatSessionMessage`、`formatStorageMessage` |

`app/src/main/java/com/hxb/myandroidapp_1021/` 下 `android.util.Log` 与 `Log.*` 仅保留 `core/network/NetworkLogger.kt` 1 处。

### 3.2 公共文案（`feedback/shared/`）

| 文件 | 成员 |
|---|---|
| `ListMessage.kt` | `EMPTY_ORDER`、`EMPTY_TOOL_DETAIL`、`NO_MATCHING_DATA`、`LOAD_MORE_FAILED`、`RETRY`、`NO_MORE_DATA` |
| `ValidationMessage.kt` | `INVALID_DATE_FORMAT`、`INVALID_DATE_RANGE` |
| `ScanMessage.kt` | `LOCATION_NOT_READ`、`MANUAL_CONFIRM_TITLE`、`emptyReadTools`、`emptyUnreadTools`、`manualReadCount`、`cancelReadCount` |
| `PickingMessage.kt` | `CONFIRM_BATCH`、`batchSummary` |
| `PutawayMessage.kt` | `RFID_CHECK_REQUIRED`、`CONFIRM_PUTAWAY`、`SUCCESS`、`batchSuccess` |

### 3.3 公共分页与列表组件

- `PagedListState.kt` 新增 `loadError: String? = null`。
- `PagedListController.kt` 区分首载/重查失败（无可用数据时写入 `loadError`）与下拉刷新失败（保留列表、仅弹 Toast、`loadError = null`）。
- `PagedOrderList.kt` 在 `hasLoaded && !isRefreshing && items.isEmpty() && loadError != null` 时持续显示错误原因与 `retryText`（默认 `ListMessage.RETRY` = `"点击重试"`），避免误显示空文案。
- `ManualPickingList.kt` 新增带默认值的 `emptyReadText` / `emptyUnreadText`，4 个扫描页均显式传入各自的 `*ScanFeedback`；弹窗标题与数量文案使用 `ScanMessage`。
- `ClosePickingOrderDialog.kt` 改为接收 `message: String`，由 `PickingListScreen` 传入 `PickingListFeedback.closeOrderConfirm(remaining)`。

### 3.4 全部 13 个业务模块（21 个 `*Feedback.kt`）

| 业务包 | 页面 Feedback 文件 | 说明 |
|---|---|---|
| `putaway` | `PutawayListFeedback`、`PutawayConfirmFeedback` | 示范模块；`PutawayConfirmViewModel` 接入 `ScannerException` |
| `otherputaway` | `OtherPutawayListFeedback`、`OtherPutawayScanFeedback` | 保留“请扫描或输入实际货位码”“上架至以下货位”；补齐取消传播与加载/提交兜底 |
| `returns` | `ReturnListFeedback`、`ReturnScanFeedback` | 保留“上架至目标货位”及空货位直接返回逻辑；补齐取消传播与加载/提交兜底 |
| `picking` | `PickingListFeedback`、`PickingScanFeedback` | `PickingListScreen` 保持 `emptyText = ""`；接入关闭确认与成功提示 |
| `otherpicking` | `OtherPickingListFeedback`、`OtherPickingScanFeedback` | 接入 `PickingMessage` 与取消传播/兜底 |
| `tempborrow` | `TempBorrowListFeedback`、`TempBorrowSearchToolsFeedback`、`TempBorrowConfirmFeedback` | 覆盖表单校验、搜索无匹配、两种借出成功提示及兜底 |
| `tempreturn` | `TempReturnListFeedback`、`TempReturnConfirmFeedback` | 覆盖归还信息校验、成功提示及兜底 |
| `stockdetail` | `StockDetailListFeedback` | 覆盖空态、日期校验引用、好坏件变更成功/失败兜底 |
| `overduealert` | `OverdueAlertListFeedback` | 覆盖空态、分页与日期校验引用 |
| `login` | `LoginFeedback` | 登录未知异常兜底 |
| `dashboard` | `DashboardFeedback` | 工作台加载失败兜底与退出失败提示 |
| `serverconfig` | `ServerConfigFeedback` | 新增 `isValidAddress` 供 `testConnection` 校验；`healthy == false` 改抛 `SERVERCONFIG-API-002` |
| `scanconfig` | `ScanConfigFeedback` | 恢复默认确认文案、4 条过滤校验、读写兜底与 `StorageException` |

## 4. 验证状态与剩余事项

- 最近一次 `.\gradlew.bat :app:compileDebugKotlin --console=plain`：`BUILD SUCCESSFUL`。
- `git diff --check` 通过；`app/src/main` 注释 `[]` 为 0 处；`feedback/shared` 直引为 0 处；`internal` 为 0 处；`AUTH-ERR` / `STORAGE-ERR` / `RFID-ERR` / `SCANNER-ERR` 编号唯一。
- **未完成 / 待确认**：
  1. **真机联调**：RFID 盘存、实体键、光学扫码异常、音效降级、DataStore/Keystore 异常、断网首载/刷新/翻页失败、401/并发与窗口保留。
  2. **业务/后端待确认项**：见 [上线风险检查报告](standards/上线风险检查报告.md)（`R02` 库存筛选范围、`R03` 普通拣选回执校验、`R04` HTTP 部署条件、`PickingListScreen` 空态 `""`、`ReturnScanViewModel` 空货位直接返回）。
  3. **存量清单快照**：[错误与提示清单](standards/错误与提示清单.md) 仍为 `2ab1558` 基线快照，如进入上线验收阶段再按需全量重刷。
  4. **测试阶段**：按规范非测试阶段不新增测试类。
