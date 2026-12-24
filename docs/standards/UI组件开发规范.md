# UI组件开发规范

业务页面的文件结构和页面预览见 [Feature 模块开发规范](Feature模块开发规范.md#screenkt)。

## 组件存放、命名与复用

`core/ui/model/` 中的展示数据模型必须由至少两个业务模块实际使用。共享 UI 枚举放在 `core/ui/enums/`。禁止引用废弃的 `data/models`。

共享点击节流函数 `rememberThrottledClick` 放在 `core/ui/components/button/ThrottledClick.kt`。导航输入锁 `LocalNavigationInputLocked` 与 `OverlayWindow` 同文件声明。扫描动画反馈放在 `core/ui/components/animation/ScanFeedback.kt`。

直接创建独立窗口（如 `BasicAlertDialog`、`ModalBottomSheet`、`DropdownMenu`、`DatePickerDialog`、`Popup`）时，使用 `components/window/OverlayWindow.kt` 中的 `OverlayWindow` 包裹窗口。仅由它读取导航输入锁，复用已封装的窗口组件时无需重复包裹。转场锁定时窗口内容会退出组合，需要保留的状态、触发控件和需要继续执行的关闭动画逻辑放在容器外。

- 所有封装组件（包括通用组件和业务专属组件）统一放在 `core/ui/components/` 下。按组件类型划分目录，目录名使用小写英文单数，例如 `button/`、`card/`、`dialog/`、`drawer/`、`list/`。不按业务模块或页面划分目录。
- **组件名必须准确表达实际功能或关键行为，让人从名称就能判断用途。** 通用组件按功能命名，例如 `FilterButton`。业务专属组件以业务名加功能名命名，例如 `PickingOrderCard`。避免仅靠编号区分组件。
- 每个文件只暴露一个组件，文件名与该组件函数名一致，禁止同名重载。
- 与组件类型紧密相关的交互和动画辅助逻辑可以放在对应组件目录。跨组件共享的动画状态和控制逻辑统一放在 `core/ui/components/animation/`。仅包含辅助逻辑、没有独立可视内容的文件无需预览。
- **组件预览** `core/ui/components/` 及其子目录下的每个组件文件都必须在文件末尾添加一个带 `@Preview` 和 `@Composable` 的私有预览函数。预览函数不计入对外暴露的组件数量。
- 仅供当前文件使用的辅助组件必须声明为 `private`，不得声明为 `internal` 或公开组件。子组件需要被其他组件或页面跨文件调用时，必须按组件类型独立建文件，例如将 `OrderFilterRow` 中需要复用的筛选按钮提取到 `button/FilterButton.kt`。
- **组件依赖** `core/ui/components/` 下的组件不得直接依赖 `feature/` 下的业务类，包括 ViewModel、UiState、业务模型、枚举、Repository 和 UseCase。通过展示数据、泛型参数、公共展示模型和事件回调与页面交互。
- **组件职责** 组件负责展示、样式、布局和自身交互，可管理菜单展开等局部交互状态。业务状态由 ViewModel 管理，业务规则由 UseCase 和业务模型处理。
- **组件封装** 具有统一样式、固定交互行为或独立展示职责的控件应封装为组件。基础布局容器可直接使用 Compose 原生组件，例如 `Row`、`Column` 和 `Box`。
- **组件复用** 新增组件前必须检查已有实现。功能和交互一致时优先复用，存在合理差异时通过必要参数或 Compose 插槽组合。

## 界面行为

- **抽屉** 所有抽屉都必须在 `ModalBottomSheet` 中显式设置 `sheetGesturesEnabled = false`，禁用抽屉拖动手势。
- **布局** 根据数据内容、数量及文本长度自适应。模拟数据也按真实接口的方式组织和渲染，避免固定条数或尺寸造成遮挡、溢出和错位。没有明确需求时不新增服务端布局协议或框架。
- **按钮** 普通、文字、图标和悬浮按钮统一使用 `RoundedCornerShape(4.dp)`，禁用胶囊形和圆形。仅 `ScrollToTopButton` 使用圆形悬浮按钮。
- **文案** `contentDescription` 一律用英文。独立的成功、失败和连接错误等消息统一用 `ToastNotification`，不直接用 `Text`。设计、预览和开发页面时，除非用户要求，不主动添加功能、操作、联动或配置说明，包括提示卡、气泡和 Toast。

## 输入焦点

所有可编辑输入框接入 `Modifier.inputFocusDismissal()`，复用 `core/ui/components/input/InputFocusDismissal.kt`。

- 主页面使用 `MainActivity` 根部的 `InputFocusDismissal`，禁止在 `Scaffold` 内容区嵌套同名容器覆盖 `LocalInputFocusOwner`。弹窗和抽屉等独立窗口在各自内容内部放置容器。
- 点击输入框外部（包括标题和空白处）清除焦点、收起键盘并保留输入值。按钮和列表项仍执行原动作。点击另一个输入框直接切换焦点并保持键盘显示。拖动滚动不算点击，框内编辑不受影响。
