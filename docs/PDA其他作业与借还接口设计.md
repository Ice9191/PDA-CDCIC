# PDA 其他作业与借还接口设计（后端评审稿）

本稿与当前 Android 客户端请求一致。除已复用的 EPC 查询外，以下 17 个接口均为拟新增接口，尚未与服务端联调。路径以应用配置的 API 根地址为基准。所有示例为虚构数据。

## 1. 先确认业务联动

1. 新建临时借用单时，服务端校验可借库存、锁定器具并生成关联的其他拣选任务。任务的 `upstreamType` 为 `TEMPORARY`，`upstreamNo` 为借用单号。拣选成功后更新对应借用明细的 `picked`。
2. 临时借用按行确认，全部借出后生成且仅生成一张对应的临时归还单。归还单的 `borrowOrderNo` 指向借用单。已拣选和已借出是两个独立状态。
3. 临时归还按行确认，服务端把已归还的器具加入相应的其他上架任务。任务的 `upstreamType` 为 `TEMPORARY`，`upstreamNo` 为临时归还单号。上架成功后才按实际货位更新在库状态。
4. 常规归还上架单独走归还上架接口。损坏、待送检行保留展示，不可上架。各单号由服务端生成，客户端不拼接单号、不在本机生成关联任务。

### 待评审的业务决定

- PDA 目前只展示拣选进度，不强制拦截未拣选行。若必须先拣选，由服务端拒绝提前借出并返回原因，前端可同步调整。
- 同一临时归还单分次归还，建议按单号合并未关闭的上架任务，已关闭时另建任务。请确认是否需要按归还库位拆单。
- 建议同一单据内行号、RFID 分别唯一。若存在同一标签多行、行号带前导零或非数字的情况，联调前需调整双方契约。

## 2. 通用协议

- 请求头使用 `Authorization: Bearer <token>`。POST 请求使用 `Content-Type: application/json; charset=UTF-8`。操作人、可见范围和操作权限从登录会话获取，由服务端校验。
- 成功须同时满足 HTTP 200 和整数 `code = 0`。响应为 JSON 对象，`message` 为可选字符串。除未绑定 EPC 外，成功必须返回非空 `data`。失败使用非零业务码和可直接展示的中文 `message`。
- 下文的查询条件标为可选时，未填写则省略。其余示例中的字段全部必传，类型以 JSON 为准，不传 `null`。尚无值的非关键字符串用空串，集合用空数组。单号和 RFID 始终为字符串，保留前导零。行号为整数。日期用 `yyyy-MM-dd`，时间用 `yyyy-MM-dd HH:mm:ss`，统一按业务所在地时间。
- 客户端按枚举英文代码传输，中文仅作界面展示。未知代码会被判为无效响应。工器具原始 EPC 仅用于解析，作业接口均使用解析后的业务 RFID。

### 失败响应示例

```json
{
  "code": 409,
  "message": "该行已在其他终端完成上架，请刷新单据",
  "data": null
}
```

| 建议错误码 | 场景                                                 |
|------------|------------------------------------------------------|
| 400        | 请求缺字段、枚举非法或货位无效                       |
| 401        | 登录过期                                             |
| 403        | 无操作权限                                           |
| 404        | 单据或明细不存在                                     |
| 409        | 库存被占用、单据已关闭、状态冲突或行号与 RFID 不匹配 |
| 500        | 服务端处理失败，回滚本次事务                         |

## 3. 接口清单

| 业务     | 方法 | 相对路径                               | 用途        |
|----------|------|----------------------------------------|-------------|
| 其他拣选 | POST | /open/other-picking/order/query        | 分页查询    |
| 其他拣选 | POST | /open/other-picking/order/detail/query | 按单号查询  |
| 其他拣选 | POST | /open/other-picking/confirm            | 确认作业    |
| 其他上架 | POST | /open/other-putaway/order/query        | 分页查询    |
| 其他上架 | POST | /open/other-putaway/order/detail/query | 按单号查询  |
| 其他上架 | POST | /open/other-putaway/confirm            | 确认作业    |
| 归还上架 | POST | /open/return/order/query               | 分页查询    |
| 归还上架 | POST | /open/return/order/detail/query        | 按单号查询  |
| 归还上架 | POST | /open/return/confirm                   | 确认作业    |
| 临时借用 | POST | /open/temp-borrow/order/query          | 分页查询    |
| 临时借用 | POST | /open/temp-borrow/order/detail/query   | 按单号查询  |
| 临时借用 | POST | /open/temp-borrow/confirm              | 确认作业    |
| 临时借用 | POST | /open/temp-borrow/order/create         | 新建借用单  |
| 临时借用 | GET  | /open/temp-borrow/order/options        | 建单候选项  |
| 临时归还 | POST | /open/temp-return/order/query          | 分页查询    |
| 临时归还 | POST | /open/temp-return/order/detail/query   | 按单号查询  |
| 临时归还 | POST | /open/temp-return/confirm              | 确认作业    |
| 复用     | POST | /open/picking/rfid/query               | EPC 转 RFID |

## 4. 查询、提交和重试

### 字段说明

仅各接口示例中出现的字段参与该接口。下表中的斜杠分隔不同字段。

| 字段                                 | 类型             | 业务含义与校验                                         |
|--------------------------------------|------------------|--------------------------------------------------------|
| orderNo                              | string           | 请求中的目标作业单号。明细中的同名字段须与所属单据一致 |
| pickingOrderNo / putawayOrderNo      | string           | 其他拣选单号或其他上架单号，不可用上游单号替代         |
| upstreamType / upstreamNo            | string           | 来源类型及来源单号，临时任务分别关联借用单或临时归还单 |
| returnOrderNo / borrowOrderNo        | string           | 常规归还上架的来源归还单号、临时归还的来源借用单号     |
| workOrderNo / workshop / workGroup   | string           | 工单号、车间名、工班名，选项传展示名称                 |
| plannedDate / closed                 | string / boolean | 计划日期、是否关单。关单后禁止继续提交                 |
| details / items                      | array            | 完整单据的所有明细、上架请求本次选中的行               |
| lineNo / rfid                        | integer / string | 单内稳定行号、业务标签编码。二者必须对应同一条明细     |
| rfids                                | string[]         | 其他拣选或新建临时借用时选中的业务标签编码             |
| itemCode / description / unit        | string           | 物资编码、器具名称或物资描述、计量单位                 |
| batchNo / warehouse                  | string           | 物资批次号、仓库名称                                   |
| location                             | string           | 拣选或候选库存的存放货位，上架作业的建议货位           |
| locationCode / actualLocation        | string           | 本次提交的实际货位码、响应中已确认的实际货位码         |
| borrower / returner / returnLocation | string           | 借用人、归还人、归还登记库位，人员字段传展示名称       |
| picked                               | boolean          | 该借用明细是否已完成其他拣选，不等同于已借出           |
| borrowTime / returnTime              | string           | 借出时间、归还时间，由服务端记录                       |
| putawayBy / putawayAt                | string           | 最近一次上架的操作人和操作时间                         |
| createdBy / updatedBy                | string           | 创建人、最后更新人                                     |
| createdAt / updatedAt                | string           | 创建时间、最后更新时间                                 |
| remark                               | string           | 用户填写的备注                                         |

### 分页查询

`pageNo` 从 1 开始，`pageSize` 为正整数，默认 20。可选的 `keyword` 按包含匹配，`status`、`upstreamType` 精确匹配，多个条件取交集。先按权限和条件过滤，再按稳定顺序分页，建议更新时间倒序、单号作为次排序。每页不得重复单号。`total` 为筛选后的单据总数。列表需要完整明细以计算进度，勿将明细分页。

空结果仍返回完整的分页对象。

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "pageNo": 1,
    "pageSize": 20,
    "total": 0,
    "rows": []
  }
}
```

### EPC 查询

复用现有 `POST /open/picking/rfid/query`，适用于其他拣选、其他上架和归还上架。未绑定时返回成功且 `data` 为 `null`，已绑定时直接返回字符串。

```json
{"epc": "E2000011"}
```

```json
{"code": 0, "message": "成功", "data": "R001"}
```

### 提交一致性

- 以单据为单位检查操作权限、可操作状态、行号、RFID 和货位。整批成功或整批回滚。写入、库存变化及关联任务创建应保持一致。操作人与时间由服务端填写。
- 同一单据同一行已完成同一操作时，重试返回当前完整单据，不重复记账或生成下游单据。若目标货位等关键数据冲突，返回冲突原因。新建接口暂未传请求流水号，超时后应先查单核实。
- 客户端会核对响应单号和提交明细。请返回提交后的完整单据，包含刚刚完成的行和未提交的行，不要仅返回布尔值、行数、单号或未完成行。

## 5. 其他拣选

列表关键词匹配拣选单号或上游单号。详情和确认请求的 `orderNo` 对应响应的 `pickingOrderNo`。

单头状态只用于查询。关单优先返回关闭状态，未关闭时按明细完成数量区分待处理、部分完成、全部完成。响应单头用 `closed` 和 `details` 表达进度。

| 字段         | 代码与含义                                                                                               |
|--------------|----------------------------------------------------------------------------------------------------------|
| upstreamType | TEMPORARY（临时拣选）、INSPECTION（送检拣选）、REPAIR（送修拣选）、SCRAP（报废拣选）、RETURN（退货拣选） |
| 单头 status  | PENDING（待拣选）、PARTIALLY（部分拣选）、COMPLETED（已拣选）、CLOSED（已关闭）                          |
| 明细 status  | UNPICKED（未拣选）、PICKED（已拣选）                                                                     |

### 分页请求 /open/other-picking/order/query

```json
{"keyword": "001", "status": "PENDING", "upstreamType": "TEMPORARY", "pageNo": 1, "pageSize": 20}
```

### 详情请求 /open/other-picking/order/detail/query

```json
{"orderNo": "XJ001"}
```

以下为成功响应。列表的每个 `rows[]` 元素和写入成功后的 `data` 都采用这一完整单据格式。

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "pickingOrderNo": "XJ001",
    "upstreamType": "TEMPORARY",
    "upstreamNo": "LSJC001",
    "workshop": "一车间",
    "workGroup": "一班",
    "plannedDate": "2026-12-23",
    "closed": false,
    "details": [
      {
        "lineNo": 1,
        "rfid": "R001",
        "itemCode": "M001",
        "description": "扭矩扳手",
        "unit": "件",
        "batchNo": "B01",
        "warehouse": "主库",
        "location": "A01",
        "status": "UNPICKED"
      }
    ]
  }
}
```

### 确认请求 /open/other-picking/confirm

一次提交当前已核对的非空 RFID 集合。确认后所有目标行状态为 `PICKED`。

```json
{
  "orderNo": "XJ001",
  "rfids": [
    "R001"
  ]
}
```

## 6. 其他上架

列表关键词匹配上架单号或上游单号。详情和确认请求的 `orderNo` 对应响应的 `putawayOrderNo`。

单头状态只用于查询。关单优先返回关闭状态，未关闭时按明细完成数量区分待处理、部分完成、全部完成。响应单头用 `closed` 和 `details` 表达进度。

| 字段         | 代码与含义                                                                                               |
|--------------|----------------------------------------------------------------------------------------------------------|
| upstreamType | TEMPORARY（临时归还）、INSPECTION（送检归还）、REPAIR（送修归还）、SCRAP（报废归还）、RETURN（退货归还） |
| 单头 status  | PENDING（待上架）、PARTIALLY（部分上架）、COMPLETED（已上架）、CLOSED（已关闭）                          |
| 明细 status  | PENDING（待上架）、COMPLETED（已上架）                                                                   |

### 分页请求 /open/other-putaway/order/query

```json
{"keyword": "001", "status": "PENDING", "upstreamType": "TEMPORARY", "pageNo": 1, "pageSize": 20}
```

### 详情请求 /open/other-putaway/order/detail/query

```json
{"orderNo": "SJ001"}
```

以下为成功响应。列表的每个 `rows[]` 元素和写入成功后的 `data` 都采用这一完整单据格式。

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "putawayOrderNo": "SJ001",
    "upstreamType": "TEMPORARY",
    "upstreamNo": "LSGH001",
    "createdAt": "2026-12-23 09:00:00",
    "closed": false,
    "details": [
      {
        "lineNo": 1,
        "rfid": "R001",
        "itemCode": "M001",
        "description": "扭矩扳手",
        "unit": "件",
        "location": "A01",
        "actualLocation": "",
        "status": "PENDING"
      }
    ]
  }
}
```

### 确认请求 /open/other-putaway/confirm

单件、批量共用此接口。 `items` 至少一行，每个元素包含同一行的行号和 RFID。所有目标行须变为 `COMPLETED`，且 `actualLocation` 必须等于本次 `locationCode`。

```json
{
  "orderNo": "SJ001",
  "locationCode": "A01",
  "items": [
    {
      "lineNo": 1,
      "rfid": "R001"
    }
  ]
}
```

## 7. 归还上架

列表关键词匹配上架单号或归还单号。详情和确认请求的 `orderNo` 对应响应的 `orderNo`。

| 字段        | 代码与含义                                                                            |
|-------------|---------------------------------------------------------------------------------------|
| 单头 status | PENDING（待上架）、PARTIALLY（部分上架）、COMPLETED（已上架）                         |
| 明细 status | PENDING（待上架）、COMPLETED（已上架）、DAMAGED（损坏）、PENDING_INSPECTION（待送检） |

### 分页请求 /open/return/order/query

```json
{"keyword": "001", "status": "PENDING", "pageNo": 1, "pageSize": 20}
```

### 详情请求 /open/return/order/detail/query

```json
{"orderNo": "GH001"}
```

以下为成功响应。列表的每个 `rows[]` 元素和写入成功后的 `data` 都采用这一完整单据格式。

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "orderNo": "GH001",
    "returnOrderNo": "GHD001",
    "workOrderNo": "GD001",
    "createdBy": "张三",
    "createdAt": "2026-12-23 09:00:00",
    "updatedBy": "张三",
    "updatedAt": "2026-12-23 09:00:00",
    "putawayBy": "",
    "putawayAt": "",
    "location": "A01",
    "status": "PENDING",
    "details": [
      {
        "orderNo": "GH001",
        "lineNo": 1,
        "rfid": "R001",
        "itemCode": "M001",
        "description": "扭矩扳手",
        "unit": "件",
        "createdBy": "张三",
        "createdAt": "2026-12-23 09:00:00",
        "updatedBy": "张三",
        "updatedAt": "2026-12-23 09:00:00",
        "actualLocation": "",
        "status": "PENDING"
      }
    ]
  }
}
```

### 确认请求 /open/return/confirm

单件、批量共用此接口，只有 `PENDING` 行允许上架。 `items` 至少一行，每个元素包含同一行的行号和 RFID。所有目标行须变为 `COMPLETED`，且 `actualLocation` 必须等于本次 `locationCode`。

```json
{
  "orderNo": "GH001",
  "locationCode": "A01",
  "items": [
    {
      "lineNo": 1,
      "rfid": "R001"
    }
  ]
}
```

## 8. 临时借用

列表关键词匹配借用单号、工单号或借用人。详情和确认请求的 `orderNo` 对应响应的 `orderNo`。

| 字段        | 代码与含义                            |
|-------------|---------------------------------------|
| 单头 status | PENDING（待确认）、BORROWED（已借出） |
| 明细 status | PENDING（待确认）、BORROWED（已借出） |

### 分页请求 /open/temp-borrow/order/query

```json
{"keyword": "001", "status": "PENDING", "pageNo": 1, "pageSize": 20}
```

### 详情请求 /open/temp-borrow/order/detail/query

```json
{"orderNo": "LSJC001"}
```

以下为成功响应。列表的每个 `rows[]` 元素和写入成功后的 `data` 都采用这一完整单据格式。

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "orderNo": "LSJC001",
    "status": "PENDING",
    "workOrderNo": "GD001",
    "borrower": "李四",
    "workshop": "一车间",
    "workGroup": "一班",
    "borrowTime": "",
    "remark": "",
    "createdBy": "张三",
    "createdAt": "2026-12-23 09:00:00",
    "updatedBy": "张三",
    "updatedAt": "2026-12-23 09:00:00",
    "details": [
      {
        "orderNo": "LSJC001",
        "lineNo": 1,
        "status": "PENDING",
        "rfid": "R001",
        "itemCode": "M001",
        "description": "扭矩扳手",
        "unit": "件",
        "createdBy": "张三",
        "createdAt": "2026-12-23 09:00:00",
        "updatedBy": "张三",
        "updatedAt": "2026-12-23 09:00:00",
        "picked": false
      }
    ]
  }
}
```

### 建单候选项 /open/temp-borrow/order/options

GET，无请求体。返回当前用户可选的车间、工班、借用人和可借器具。该接口当前一次返回全部候选项，PDA 在本地按 RFID、物资编码或名称搜索。库存量较大时需评估分页。

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "workshops": [
      "一车间"
    ],
    "workGroups": [
      "一班"
    ],
    "borrowers": [
      "李四"
    ],
    "inventory": [
      {
        "rfid": "R001",
        "itemCode": "M001",
        "description": "扭矩扳手",
        "unit": "件",
        "location": "A01"
      }
    ]
  }
}
```

### 新建请求 /open/temp-borrow/order/create

借用人不能为空，`rfids` 至少一件且不可重复。工单、车间、工班和备注未填传空串。成功返回新建的完整借用单，RFID 集合与请求一致。并发创建须原子校验可借状态，重复占用应返回冲突，不重复建单。

```json
{
  "workOrderNo": "GD001",
  "borrower": "李四",
  "workshop": "一车间",
  "workGroup": "一班",
  "remark": "",
  "rfids": [
    "R001"
  ]
}
```

### 确认请求 /open/temp-borrow/confirm

按行提交，响应目标行状态为 `BORROWED`。全部借出时单头也为 `BORROWED`，填入借出时间。

```json
{
  "orderNo": "LSJC001",
  "lineNo": 1,
  "rfid": "R001"
}
```

## 9. 临时归还

列表关键词匹配来源借用单号、工单号或借用人。详情和确认请求的 `orderNo` 对应响应的 `orderNo`。

| 字段        | 代码与含义                            |
|-------------|---------------------------------------|
| 单头 status | PENDING（待确认）、RETURNED（已归还） |
| 明细 status | PENDING（待确认）、RETURNED（已归还） |

### 分页请求 /open/temp-return/order/query

```json
{"keyword": "001", "status": "PENDING", "pageNo": 1, "pageSize": 20}
```

### 详情请求 /open/temp-return/order/detail/query

```json
{"orderNo": "LSGH001"}
```

以下为成功响应。列表的每个 `rows[]` 元素和写入成功后的 `data` 都采用这一完整单据格式。

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "orderNo": "LSGH001",
    "borrowOrderNo": "LSJC001",
    "status": "PENDING",
    "workOrderNo": "GD001",
    "workshop": "一车间",
    "workGroup": "一班",
    "borrower": "李四",
    "returner": "",
    "returnTime": "",
    "returnLocation": "",
    "remark": "",
    "createdBy": "张三",
    "createdAt": "2026-12-23 09:00:00",
    "updatedBy": "张三",
    "updatedAt": "2026-12-23 09:00:00",
    "details": [
      {
        "orderNo": "LSGH001",
        "lineNo": 1,
        "status": "PENDING",
        "rfid": "R001",
        "itemCode": "M001",
        "description": "扭矩扳手",
        "unit": "件",
        "createdBy": "张三",
        "createdAt": "2026-12-23 09:00:00",
        "updatedBy": "张三",
        "updatedAt": "2026-12-23 09:00:00"
      }
    ]
  }
}
```

### 确认请求 /open/temp-return/confirm

归还人和归还库位不能为空，工单号、备注未填写传空串。响应目标行状态为 `RETURNED`，全部归还后单头状态为 `RETURNED`。归还库位是登记信息，上架时另行确认实际货位。

```json
{
  "orderNo": "LSGH001",
  "lineNo": 1,
  "rfid": "R001",
  "returner": "李四",
  "workOrderNo": "GD001",
  "returnLocation": "A01",
  "remark": ""
}
```

## 10. 联调验收

1. 每个列表验证空结果、跨页、状态筛选、连续搜索及无权限场景。按列表单号查详情，确认所有行号、RFID 和进度一致。
2. 创建两件器具的临时借用单，在另一台终端查询其他拣选。分次拣选、确认借出，核对 `picked`、单头状态和唯一的临时归还单。
3. 登记归还人和库位，逐件归还，再从其他上架分别执行单件和批量上架。重启 PDA 后验证操作人、时间、实际货位及库存。
4. 常规归还上架覆盖正常、损坏、待送检行，验证后两类不可提交。批量混入错误行时整批不落库。
5. 模拟断网、超时重试、并发占用、重复提交和缺失响应字段。确认失败不会误报成功，原有扫描结果或表单仍可使用。
