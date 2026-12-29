# 数据字典与接口文档

后端：Spring Boot 2.7.18 + MyBatis 3.5 + PageHelper，JDK8 编译，端口默认 8080。
所有接口统一前缀 `/api`，返回结构二选一：

```json
// 普通接口
{ "code": 200, "msg": "操作成功", "data": { } }

// 分页接口
{ "code": 200, "msg": "查询成功", "total": 72, "rows": [ ] }
```

`code` 约定：`200` 成功；`500` 业务失败（`msg` 可直接展示给用户）；`401` 未登录（登录接口用）。

---

## 一、数据字典

### 1. md_customer 客户

| 字段 | 类型 | 含义 |
|---|---|---|
| id | bigint | 主键 |
| code | varchar(20) | 客户编码，唯一 |
| name | varchar(60) | 客户名称 |
| industry | varchar(20) | 汽车零部件 / 电子制造 / 家电装配 / 机械装备 / 新能源 |
| contact | varchar(20) | 联系人 |
| phone | varchar(20) | 联系电话 |
| credit_limit | decimal(14,2) | 信用额度（元） |
| salesman | varchar(20) | 业务员 |
| status | tinyint | 1 合作中 / 0 已停用 |
| create_date | date | 建档日期 |

### 2. md_material 物料

| 字段 | 类型 | 含义 |
|---|---|---|
| id / code / name | | 主键 / 物料编码 / 名称 |
| category | varchar(20) | 原材料 / 标准件 / 电子元件 / 包装材料 / 成品 |
| unit | varchar(10) | 计量单位 |
| price | decimal(12,2) | 标准售价（元） |
| safety_stock | int | 安全库存 |

### 3. sd_sales_order 销售订单（抬头）

| 字段 | 类型 | 含义 |
|---|---|---|
| id | bigint | 主键 |
| order_no | varchar(30) | 订单号，唯一，格式 `SOyyyyMMdd + 序号` |
| customer_id | bigint | 客户 ID |
| order_date | date | 下单日期 |
| status | varchar(10) | 待审核 / 已审核 / 部分发货 / 已完成 / 已取消 |
| currency | varchar(8) | 币种，默认 CNY |
| total_amount | decimal(14,2) | 订单金额 = 行金额合计 |
| salesman | varchar(20) | 业务员 |

### 4. sd_sales_order_item 销售订单行

| 字段 | 含义 |
|---|---|
| order_id | 所属订单 |
| material_id | 物料 |
| qty | 数量（decimal 保留 2 位，成品按套、原材料按 kg） |
| price | 单价（快照，可能不等于物料当前 price） |
| amount | 行金额 = qty × price |

### 5. mf_work_order 生产工单（MES）

| 字段 | 含义 |
|---|---|
| order_no | 工单号 `MO2026xxxx` |
| material_id | 产出物料 |
| plan_qty / done_qty | 计划数量 / 累计完工数量 |
| workshop | 总装一车间 / 总装二车间 / 机加车间 / 电装车间 |
| status | 待开工 / 生产中 / 已完工 / 已关闭 |
| plan_start / plan_end | 计划开工 / 计划完工 |

### 6. fi_ar_invoice 应收发票（财务 AR）

| 字段 | 含义 |
|---|---|
| invoice_no | 发票号 `ARyyyyMM + 序号` |
| customer_id | 客户 |
| invoice_date / due_date | 开票日 / 到期日 |
| amount | 应收金额 |
| received_amount | 已收金额 |

派生规则（由 SQL 计算，不落库）：

- 收款状态：`received_amount >= amount` → 已收清；`> 0` → 部分收款；否则 未收款
- 逾期天数：`GREATEST(DATEDIFF(CURDATE(), due_date), 0)`，未到期为 0
- 余额：`amount - received_amount`

### 7. sys_user 用户

`username / password（明文，练习用）/ nickname / role(admin|sales|finance|planner)`

---

## 二、接口清单

### 登录

`POST /api/login`

```json
// 请求
{ "username": "admin", "password": "admin123" }
// 返回
{ "code": 200, "msg": "操作成功", "data": { "token": "32位uuid", "username": "admin", "nickname": "系统管理员", "role": "admin" } }
```

> 练习环境后端**不校验 token**，拦截器留的 `Authorization` 只是为了让 V11 有地方可用。

### 客户

| 方法 | 路径 | 参数 | 说明 |
|---|---|---|---|
| GET | `/api/customer/list` | `pageNum`、`pageSize`、`name`（模糊匹配 code 或 name）、`industry`、`status` | 分页 |
| GET | `/api/customer/{id}` | — | 单条 |
| POST | `/api/customer` | JSON body | 新增，校验编码唯一 |
| PUT | `/api/customer` | JSON body（含 id） | 修改 |
| DELETE | `/api/customer/{id}` | — | 删除 |

### 物料

| 方法 | 路径 | 参数 |
|---|---|---|
| GET | `/api/material/list` | `name`（模糊）、`category`；**不分页**，一次返回全部（下拉框用） |

### 销售订单

| 方法 | 路径 | 参数 | 说明 |
|---|---|---|---|
| GET | `/api/salesOrder/list` | `pageNum`、`pageSize`、`keyword`（订单号或客户名）、`status`、`beginDate`、`endDate` | 分页，日期闭区间 `yyyy-MM-dd` |
| GET | `/api/salesOrder/{id}` | — | 返回 `{ order, items }` |
| POST | `/api/salesOrder` | JSON body | 不传 orderNo 时自动生成 |
| PATCH | `/api/salesOrder/{id}/status` | `{ "status": "已完成" }` | 非法状态返回 500 |

### 生产工单

| 方法 | 路径 | 参数 | 说明 |
|---|---|---|---|
| GET | `/api/workOrder/list` | `pageNum`、`pageSize`、`keyword`（工单号或物料名）、`status`、`workshop` | 分页 |
| PATCH | `/api/workOrder/{id}/progress` | `{ "doneQty": 320 }` | 累计完工数，超过计划数报错；状态自动流转 |

### 应收发票

| 方法 | 路径 | 参数 | 说明 |
|---|---|---|---|
| GET | `/api/arInvoice/list` | `pageNum`、`pageSize`、`keyword`（发票号或客户）、`status`（未收款/部分收款/已收清）、`overdueOnly`（true 只看逾期未收） | 分页，按逾期天数倒序 |

### BI 聚合

| 方法 | 路径 | 参数 | 返回 |
|---|---|---|---|
| GET | `/api/bi/kpi` | — | `{ salesAmount, orderCount, arOutstanding, overdueAmount, productionRate, runningWorkOrders }` |
| GET | `/api/bi/salesTrend` | `months`（默认 6） | `[{ month: "2026-07", amount: 945888.40 }]` |
| GET | `/api/bi/topCustomers` | `limit`（默认 5） | `[{ customerName, amount }]` |
| GET | `/api/bi/categoryShare` | — | `[{ category, amount }]` |
| GET | `/api/bi/workOrderStatus` | — | `[{ status, count }]` |
| GET | `/api/bi/aging` | — | `[{ bucket, count, amount }]`，bucket 按未到期/1-30/31-60/61-90/90+ 排序 |

---

## 三、后端代码地图（若依分层）

```
backend/src/main/java/com/erp/
├── ErpApplication.java          # 启动类 + @MapperScan
├── common/
│   ├── AjaxResult.java          # 统一返回体（若依同款）
│   ├── TableDataInfo.java       # 分页返回体
│   ├── BaseController.java      # startPage() / getDataTable()
│   ├── BusinessException.java
│   └── GlobalExceptionHandler.java
├── config/WebConfig.java        # CORS
├── controller/                  # 6 个业务 Controller + LoginController
├── service/ + service/impl/     # 接口 + 实现（业务校验在这层）
├── mapper/                      # MyBatis 接口
└── domain/                      # 实体，字段与表一一对应（无 Lombok，纯 getter/setter）
resources/
├── application.yml              # 数据源走环境变量，容器里不用改代码
└── mapper/*.xml                 # 动态 SQL
```

想看「一个请求从 Controller 到 SQL 怎么走」，按这条线读：
`controller/SalesOrderController.list` → `service/impl/SalesOrderServiceImpl.selectOrderList` → `mapper/SalesOrderMapper.xml` 的 `selectOrderList`（注意 `<where>` + `<if>` 的动态拼接）。
