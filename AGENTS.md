# PDA-CDCIC 开发规范

适用于本项目的编码、修改和审查。已确认的规则无需反复询问。用户明确调整选型或规则时，按最新要求执行。

## 1. 任务入口

执行任务前，按涉及范围阅读并遵循下列规范。跨领域任务同时阅读所有相关文档。查读 Kotlin 源码前先查测试与验证规范中的工具用法。

| 涉及范围 | 必读规范 |
| --- | --- |
| Kotlin 源码、构建脚本、Core 私有模型 | [Kotlin 代码规范](docs/standards/Kotlin代码规范.md) |
| `feature/` 业务包、分层、模型、页面、导航、分页 | [Feature 模块开发规范](docs/standards/Feature模块开发规范.md) |
| 页面布局、组件、预览、输入焦点 | [UI 组件开发规范](docs/standards/UI组件开发规范.md) |
| 网络请求、接口联调、错误处理、日志 | [网络接口开发规范](docs/standards/网络接口开发规范.md) |
| RFID、扫码、实体按键、设备生命周期 | [设备开发规范](docs/standards/设备开发规范.md) |
| 源码查读、编译、静态检查、测试 | [测试与验证规范](docs/standards/测试与验证规范.md) |

### 修改范围

- 多步骤任务先简述计划和验证方式。需求有歧义或缺少关键信息时，说明具体问题、可选方案和影响，等用户确认后再实现相关部分。
- 不要增加未要求的功能、抽象、依赖或配置。
- 只改任务涉及的内容，保留用户已有修改，不顺手重构或格式化无关文件。
- 将确认无用的死代码移到项目根目录的 `trash/` 中，包括原有的死代码和本次修改产生的死代码。

### 业务依据

1. 日常开发以用户已确认的业务流程和当前需求为准，无需重复核对《工器具库系统文档v2.docx》。仅在用户要求核对时，同时检查正文、流程图、状态图和页面示意等内嵌图片，记录图文冲突并向用户确认。
2. 未明确的字段先参考现有代码。仍无法确定时标记 `TODO: 字段未确定`，不猜测数据库列名、接口字段或类型。
3. [工器具库对接接口文档](docs/工器具库对接-接口文档.md) 描述生产管控装置与工器具库系统之间的接口，可参考编码、命名、枚举、时间、空值、分页与查询示例。PDA 登录、拣选、上架、归还、盘点、好坏件变更及额外查询条件等未覆盖内容须与后端确认，禁止推测接口路径和字段。

文档路径为 `D:\Cache\xwechat_files\wxid_8hqhdb6yab4x22_974e\msg\file\2026-11\工器具库系统文档v2.docx`

## 2. 技术栈与目录

除非用户明确调整，统一采用下列技术栈。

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

| 位置 | 职责 |
| --- | --- |
| `feature/` | 各业务的 Data、Domain 和 Presentation 分层 |
| `core/network`、`core/session` | 通用网络、登录会话和可选的 Token 加密存储 |
| `core/rfid`、`core/scanner` | 超高频 RFID、二维码和条形码设备抽象与实现 |
| `core/ui` | `theme/` 管理主题、配色与字体，`components/` 存放封装组件，`common/` 存放共享 UI 能力 |
| `di/RepositoryModule.kt` | 集中配置 Hilt。用 `@Binds` 绑定接口与实现，用 `@Provides` 提供手动创建或按环境切换的依赖 |
| `navigation/` | 类型安全路由、导航图、起始页面、跳转与返回 |
| 仓库根目录 | `docs/` 存放项目文档，`imgs/` 可存放提取的文档图片、截图和静态图片，`trash/` 暂存可能恢复的备选代码 |

向只有 `.gitkeep` 的目录添加首个正式文件时，移除该占位文件。

## 3. 完成任务

代码修改完成后按[测试与验证规范](docs/standards/测试与验证规范.md)执行编译和适当的静态检查。说明改动、验证结果及未验证事项。仅在用户明确进入测试阶段后新增测试类。
