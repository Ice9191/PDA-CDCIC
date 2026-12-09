# 停用文件归档

本目录位于 Android 源码目录之外，不参与编译。原始 package 保留，便于以后迁回。

- `ui/inspection/`：旧送检独立申请流程，原位置 `app/src/main/java/com/hxb/myandroidapp_1021/pages/inspection/`。
- `ui/repair/`：旧送修独立申请流程，原位置为相同源码根目录下的 `ui/repair/`。
- `ui/scrap/`：旧报废独立申请流程，原位置为相同源码根目录下的 `ui/scrap/`。
- `ui/scrapout/`：旧报废出库独立流程，原位置为相同源码根目录下的 `ui/scrapout/`。
- `navigation/LegacyRoutes.kt`：以上流程移出的路由声明。
- `navigation/LegacyNavGraph.kt.txt`：以上流程移出的导航注册片段；原依赖在对应模块目录中。
- `experiments/MainActivity.kt`：原先单独展示 TopAppBar 的临时入口备份；当前入口恢复为 AppNavHost。

首页仅保留入库管理、工单作业、其他作业。送检、送修、报废、退货来源仍由其他作业入口展示。
共享组件及仍被当前模块引用的模型保留在源码目录。

归档后 InfoRow、ToolScanItem 只被盘点使用，已从 ui/common/Model.kt 移至 ui/inventory/Model.kt；恢复旧模块时需同步调整这些引用。

- `components/TaskPage.kt`：停用的页面外壳，原位置为源码根目录下的 `components/TaskPage.kt`；当前五个页面直接使用 Scaffold 和 TopAppBar。

- `ui/inventory/`：停用的盘点单模块，包含列表、扫描、结果页面及 Model、ViewModel，原位置为源码根目录下的 `ui/inventory/`。
- `navigation/InventoryRoutes.kt`、`navigation/InventoryNavGraph.kt.txt`：盘点模块移出的路由和导航注册片段。

- `pages/returns/`：工单归还上架的独立确认页 `ReturnConfirmScreen.kt`、`ReturnConfirmViewModel.kt`，原位置 `../app/src/main/java/com/hxb/myandroidapp_1021/feature/returns/`；已改为扫描页内单条上架抽屉，路由 `ReturnConfirm` 一并删除。
- `pages/picking/`：工单拣选的独立确认页 `PickingConfirmScreen.kt`、`PickingConfirmViewModel.kt`，原位置 `../app/src/main/java/com/hxb/myandroidapp_1021/feature/picking/`；本批次确认已改为扫描页内的抽屉，路由 `PickingConfirm` 一并删除。
- `components/TempComponents.kt`：临时借还的共用消息提示已内联到借出/归还页面，`TempTool.fields()` 已迁入 `ui/temp/Model.kt`；原位置为源码根目录下的 `components/TempComponents.kt`。卡片外观由 `components/TempListCard.kt` 保留使用。
- `feature/tempreturn/presentation/TempReturnSearchTools.kt`：停用的“检索待还器具”页，原位置 `app/src/main/java/com/hxb/myandroidapp_1021/feature/tempreturn/presentation/`；归还单改为临时借出确认到最后一件时自动生成，待还器具直接展示在归还单确认页，路由 `TempReturnSearchTools` 一并删除。

- `feature/login/data/repository/MockLoginRepository.kt`：登录现由 `LoginRepositoryImpl` 发起真实请求，旧模拟仓库归档。
- `utils/RfidScanner.kt`、`utils/TestRfidScan.kt`：当前没有调用入口的 RFID 扫描实现和硬件测试工具。重新启用时移回应用源码根目录下的 `utils/`。
- `components/FilterChip.kt`：原筛选面板单选标签组件，原位置 `app/src/main/java/com/hxb/myandroidapp_1021/core/ui/components/FilterChip.kt`；筛选面板已统一改为 `DropdownSelection`，移入归档。
- `feature/putaway/data/repository/MockPutawayRepository.kt`：上架单列表与明细查询已切至 `PutawayRepositoryImpl`，旧模拟仓库归档。
