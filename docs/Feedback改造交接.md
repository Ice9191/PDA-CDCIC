# PDA-CDCIC · Feedback 统一反馈管理交接

**当前停在 shared 公共文案和普通上架两个页面迁移完成的位置。** 下一步建议先做其他上架（otherputaway），再做归还（returns）。这是建议顺序，尚未授权继续修改其他模块。接手后以用户最新指定的范围为准。

## 1. 接手前先确认工作区

- 本机项目 `D:\dev\PDA-CDCIC`，分支 `dev`，交接时 HEAD 为 `2ab1558`。源码根目录为 `app/src/main/java/com/hxb/myandroidapp_1021/`，下文 Kotlin 路径相对此目录。项目只有一个 Gradle 模块 `:app`。
- **成果包含大量未提交、未跟踪和已暂存的变更。** 请直接打开同一工作区。只拉取 Git 分支、只复制本文或只导出 `git diff` 都会遗漏文件。先看 `git status --short`、`git diff`、`git diff --cached`，确认本地有 [上架列表示例](../app/src/main/java/com/hxb/myandroidapp_1021/feedback/business/putaway/PutawayListFeedback.kt)、[上架确认示例](../app/src/main/java/com/hxb/myandroidapp_1021/feedback/business/putaway/PutawayConfirmFeedback.kt) 和 [最新 Feedback 规范](standards/Feedback管理开发规范.md)。如缺失，先找回原工作区。禁止用 restore、reset、clean 覆盖或清理已有成果。
- 先读 [AGENTS.md](../AGENTS.md) 和 [测试与验证规范](standards/测试与验证规范.md)，再查 Kotlin。按任务范围阅读 [Kotlin](standards/Kotlin代码规范.md)、[Feature](standards/Feature模块开发规范.md)、[UI](standards/UI组件开发规范.md)、[网络](standards/网络接口开发规范.md)、[设备](standards/设备开发规范.md) 规范。
- [错误与提示清单](standards/错误与提示清单.md) 和 [上线风险检查报告](standards/上线风险检查报告.md) 是改造前快照。查实际进度以源码为准，不照搬旧行号和旧结论。无需重新核对业务 Word 文档，除非用户明确要求。

## 2. 已确认的规则

1. 一次只处理一个阶段、一个职责。先说简短计划和验证方式。用户说只讨论时不改文件。遇到影响行为的歧义先说明选项并等确认。不增加功能、校验、依赖、配置、通用管理器或额外抽象。
2. **普通反馈不编号，异常错误按来源编号。** 普通反馈用 Kotlin `object`，固定文案用 `const val`，动态文案用返回 `String` 的函数，调用传命名参数。保留 UiState 字符串和 `notificationId` 等事件序号，不新增 FeedbackMessage。Toast 样式、时长、展示位置及消费机制保持原样。
3. 有用户可见反馈的页面都建 `feedback/business/<业务包>/<页面名>Feedback.kt`，即使只有一条共享提示也要提供具名引用。Screen、ViewModel 只通过本页 Feedback 取得普通文案。页面专属直接定义，同业务多页共用放本业务的 `业务名Message.kt`，两个及以上业务实际共用且语义、恢复方式一致才放 `feedback/shared/用途Message.kt`。业务之间不互引。公共组件不依赖业务页面，组件间接展示的提示也应能从页面 Feedback 查到。
4. 纳入空数据、失败占位及兜底、输入校验、操作提醒、确认内容、成功、部分成功、失败明细模板和重试引导。普通标题、字段名、按钮、输入占位符、状态、统计和预览数据留原处。正常未读到货位码属于提醒，设备执行失败属于异常。普通表单校验、按钮禁用、重复操作保护、RFID 未匹配无需统一抛异常。
5. 错误定义只维护一次。页面不要复制网络、接口、业务、设备等异常或后端动态消息。额外恢复提示可由页面提供。不得把未知异常原文、类名或堆栈直显。保留取消异常传播、重试条件、草稿、扫描结果、提交锁恢复和原有业务判定。
6. 除用户明确要求的网络接口日志外不新增日志。暂不实施自动化扫描或双向检查机制，不新增测试类。类型、注解、函数在文件顶部 import，冲突用别名。注释用 `//` 或多行 KDoc。被完整替代的旧文件及确认无用的死代码按项目规则移到根目录 `trash/`，不要保留两套实现。

## 3. 已完成并核对的源码

| 范围 | 当前实现 |
|---|---|
| 网络 | `feedback/error/NetworkError.kt` 有 NET-001 至 NET-014。12 个 API 文件、35 个方法绑定 API-001 至 API-035。HttpClient 自动取 ApiId，保留 `core/network/exception/NetworkException.kt`。不要重新引入 FeedbackException。已处理 401、上架重试和 RFID 网络查询等路径 |
| 接口响应 | `feedback/error/ApiError.kt` 提供 code、reason。12 个业务枚举共 67 个来源编号。Repository 使用 `throw NetworkException(PickingApiError.ORDER_LIST_DATA_NULL)`。有跨行调用，单行搜索可能只数到 66 处 |
| 业务校验 | `feedback/error/ServiceError.kt` 提供 code、reason、userMessage。`feedback/other/ServiceException.kt` 独立于 NetworkException。4 个提交 UseCase 的 6 处 require 已替换，4 个 ViewModel 已分别捕获并恢复状态 |
| 展示 | `feedback/other/FeedbackNotification.kt` 组合提示和编号。网络示例 `[API-002 / NET-002]`，接口响应示例 `[PICKING-API-001]`，业务校验示例 `[PUTAWAY-SER-001]`。普通反馈不再追加编号 |

上架 3 处业务校验依次为空批次、单号不一致或行号/RFID 为空、批次行号重复。其他拣选、其他上架、归还各 1 处校验仍为可提交明细为空或数量与所选行号数量不符。编号分别为 OTHERPICKING-SER-001、OTHERPUTAWAY-SER-001、RETURNS-SER-001。不要再次迁移这些错误。

## 4. shared 和普通上架示范

[shared 目录](../app/src/main/java/com/hxb/myandroidapp_1021/feedback/shared/) 已有以下 5 个文件。部分定义要等后续业务接入，暂时没有调用方不代表死代码。

| 文件 | 已有成员 |
|---|---|
| ListMessage | EMPTY_ORDER、EMPTY_TOOL_DETAIL、NO_MATCHING_DATA、LOAD_MORE_FAILED、NO_MORE_DATA |
| ValidationMessage | INVALID_DATE_FORMAT、INVALID_DATE_RANGE |
| ScanMessage | LOCATION_NOT_READ、emptyReadTools、emptyUnreadTools |
| PickingMessage | CONFIRM_BATCH、batchSummary |
| PutawayMessage | RFID_CHECK_REQUIRED、CONFIRM_PUTAWAY、SUCCESS、batchSuccess |

公共侧已修改 `DateUtils.kt`、`QueryDialog.kt`、`ManualPickingList.kt`、`PagedOrderList.kt`。分页组件新增带默认值的 `loadMoreFailedText` 和 `noMoreDataText`，其他业务沿用默认值。日期校验逻辑仍在 DateUtils。公共组件已接入不等于各业务页面已经迁移。

- `PutawayListFeedback` 管理“暂无上架单”和两个分页提示。对照 `feature/putaway/presentation/list/PutawayListScreen.kt` 查看参数传递。
- `PutawayConfirmFeedback` 管理无匹配明细、加载/扫描/提交失败兜底、未读到货位码、成功数量、失败行、部分成功汇总和原货位重扫提示。对照 `feature/putaway/presentation/confirm/` 下的 Screen 和 ViewModel。未分类异常现已改用中文兜底，网络和业务异常仍保留编号。结果不确定时锁定原货位的逻辑保持不变。
- 页面级 Feedback 目前只有上述两个。其他业务仍有硬编码，未做全项目替换。公共分页首次失败、刷新失败与空态区分仍待专项处理。

## 5. 后续建议，按用户确认逐步实施

| 顺序 | 范围 | 重点 |
|---|---|---|
| 1 | otherputaway | 建 OtherPutawayListFeedback 和 OtherPutawayScanFeedback。列表引用公共空单据、分页提示。扫描页接入 RFID 核对、未读货位码、单件/批量成功和上架确认。保留“请扫描或输入实际货位码”和“上架至以下货位”专属表达 |
| 2 | returns | 文件名用 ReturnListFeedback、ReturnScanFeedback。归还确认用“上架至目标货位”。当前空货位存在直接返回逻辑，不照搬其他上架的提示。两模块提交失败均应解除提交锁、保留输入并退出成功路径 |
| 3 | picking、otherpicking | 批次确认和数量用 PickingMessage。普通拣选的关闭风险确认位于 ClosePickingOrderDialog，成功提示在列表 ViewModel。普通拣选列表当前 emptyText 为空字符串，不擅自补文案 |
| 4 | tempborrow、tempreturn | 借出列表、器具搜索、借出确认、归还列表、归还确认。关注表单校验、搜索空条件、两种借出成功结果及跨页反馈 |
| 5 | stockdetail、overduealert | 专属空态、好坏件变更成功、日期校验和分页反馈 |
| 6 | login、dashboard、serverconfig、scanconfig | 区分页面提示、服务器连接状态、会话与存储错误。避免 Repository 反向依赖页面 Feedback |

另行安排 RFID、光学扫码、存储和会话错误管理，核对并处理旧快照中记录的 8 处非网络日志，统一首次加载、刷新、分页及重试行为，按实际结果更新清单和风险报告。不要在页面文案迁移中顺带完成这些任务。

## 6. 验证及交接边界

上次代码变更后 `.\gradlew.bat :app:compileDebugKotlin --console=plain` 成功，已做差异和空白字符检查。**未进行完整真机联调**，编译通过不代表扫码、网络重试、窗口保留和反馈展示已经实测。

接手后优先使用 pda-kit 的 outline、build、convention_audit，root 指向项目根目录。工具不可用时回退到普通查读、Gradle 编译及针对性静态检查。逐页核对实际触发点、最终展示点、动态参数、异常编号、失败后的状态恢复。使用 `git diff --check`，同时单独检查未跟踪的新文件。汇报实际改动、验证结果和未验证事项，不提交或覆盖其他已有修改。

## 7. 可复制给下一位 agent 的开场指令

> 继续 D:\dev\PDA-CDCIC 的 Feedback 改造。先读 AGENTS.md、docs/Feedback改造交接.md 和涉及范围的最新规范，检查工作区是否包含未提交成果。先核对普通上架示例和其他上架页面现状，列出下一阶段最小修改范围和验证方式，等我确认后再改代码。不要一次性迁移所有业务。
