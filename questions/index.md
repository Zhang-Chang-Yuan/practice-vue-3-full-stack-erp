# 题目索引（24 题）

> 搜代码里的 `TODO Vxx` 就能定位到答题位置。做完一题，用 `tools/check-todos.sh` 看进度。

> 当前 **24 题**全部属于第 `01` 期，题面在 `questions/01/Vxx/README.md`。`questions/` 是期目录的父级，后续新题在 `questions/` 下新建 `02/`、`03/` 等期目录。

## 总览

| 题号 | 档位 | 标题 | 场景域 | 答题文件 | TODO 标记 | 依赖 | 用时 |
|---|---|---|---|---|---|---|---|
| V01 | L1 | [数字卡片格式化](01/V01/README.md) | BI 工作台 | `components/StatCard/index.vue` | V01-1、V01-2 | — | 20' |
| V02 | L1 | [客户表格的列](01/V02/README.md) | ERP 客户 | `views/erp/customer/index.vue` | V02-1~3 | V17（颜色） | 25' |
| V03 | L1 | [本页金额合计](01/V03/README.md) | ERP 销售 | `views/erp/salesOrder/index.vue` | V03 | — | 20' |
| V04 | L1 | [侧边栏菜单](01/V04/README.md) | 框架 | `layout/index.vue` | V04-1、V04-2 | — | 25' |
| V05 | L1 | [加载态与空态](01/V05/README.md) | MES 工单 | `views/mes/workOrder/index.vue` | V05 | — | 20' |
| V06 | L2 | [查询条件与重置](01/V06/README.md) | ERP 客户 | `views/erp/customer/index.vue` | V06-1~3 | — | 25' |
| V07 | L2 | [表单校验规则](01/V07/README.md) | ERP 客户 | `views/erp/customer/index.vue` | V07 | — | 25' |
| V08 | L2 | [分页组件封装](01/V08/README.md) | 公共组件 | `components/Pagination/index.vue` | V08 | — | 35' |
| V09 | L2 | [新增/编辑提交](01/V09/README.md) | ERP 客户 | `views/erp/customer/index.vue` | V09 | V12 | 30' |
| V10 | L2 | [工单进度与状态](01/V10/README.md) | MES 工单 | `views/mes/workOrder/index.vue` | V10 | V17 | 25' |
| V11 | L3 | [axios 封装与拦截器](01/V11/README.md) | 基础设施 | `utils/request.js` | V11-1、V11-2 | — | 30' |
| V12 | L3 | [客户 API 模块](01/V12/README.md) | ERP 客户 | `api/customer.js` | V12 | — | 20' |
| V13 | L3 | [路由守卫](01/V13/README.md) | 框架 | `router/index.js` | V13 | V18-1（token） | 25' |
| V14 | L3 | [订单详情页](01/V14/README.md) | ERP 销售 | `views/erp/salesOrder/detail.vue` | V14 | — | 40' |
| V15 | L3 | [查询参数与分页](01/V15/README.md) | ERP 销售 | `views/erp/salesOrder/index.vue` | V15 | — | 30' |
| V16 | L4 | [useTable 组合式函数](01/V16/README.md) | 经营分析 | `composables/useTable.js` | V16-1~4 | — | 45' |
| V17 | L4 | [字典映射与标签](01/V17/README.md) | 公共 | `composables/useDict.js` | V17-1、V17-2 | — | 20' |
| V18 | L4 | [Pinia 用户状态](01/V18/README.md) | 框架 | `store/modules/user.js` | V18-1~3 | — | 35' |
| V19 | L4 | [防抖搜索](01/V19/README.md) | ERP 客户 | `composables/useDebounce.js` | V19 | — | 20' |
| V20 | L5 | [ECharts 组件封装](01/V20/README.md) | BI | `components/BaseChart/index.vue` | V20 | — | 50' |
| V21 | L5 | [看板并行取数与兜底](01/V21/README.md) | BI 工作台 | `views/dashboard/index.vue` | V21 | V20（看效果） | 35' |
| V22 | L5 | [前端导出 CSV](01/V22/README.md) | 财务 AR | `utils/download.js` + `views/fi/arInvoice/index.vue` | V22-1、V22-2 | — | 40' |
| V23 | L5 | [按钮权限指令](01/V23/README.md) | 框架 | `directive/permission.js` | V23 | V18-3 | 30' |
| V24 | L5 | [页面缓存与性能](01/V24/README.md) | 框架 | `layout/index.vue` | V24 | — | 40' |

合计：L1 5 题 / L2 5 题 / L3 5 题 / L4 4 题 / L5 5 题，约 11 小时（含调试）。

## 出题范围

- [L1 · 入门（V01 ~ V05）](L1-basics.md)
- [L2 · 进阶（V06 ~ V10）](L2-intermediate.md)
- [L3 · 进阶（V11 ~ V15）](L3-intermediate.md)
- [L4 · 提高（V16 ~ V19）](L4-composition-state.md)
- [L5 · 精通（V20 ~ V24）](L5-advanced.md)

## 知识点覆盖

| 知识点 | 对应题号 |
|---|---|
| 模板语法、插值、v-if / v-for | V02、V04、V05 |
| computed 与格式化 | V01、V03 |
| 事件与 v-model | V06、V07、V10 |
| 表单校验（el-form rules） | V07、V09 |
| 组件 props / emit / 插槽 | V01、V08、V10 |
| axios 封装、拦截器 | V11、V12 |
| 路由（动态参数、守卫、meta） | V13、V14、V24 |
| 组合式 API（ref/reactive/watch/生命周期） | V16、V19、V20 |
| Pinia 状态管理 | V18、V23 |
| ECharts 集成与生命周期 | V20、V21 |
| 文件导出（Blob / BOM） | V22 |
| 权限指令 | V23 |
| 性能（防抖、缓存、实例销毁） | V19、V20、V24 |

## 建议顺序

1. **跑起来**：先按 `README.md` 把前后端启动，随便点一遍，知道每个页面对应哪块业务。
2. **L1 全做**：不涉及接口，纯模板练手，1.5 小时能过。
3. **L2 → L3**：这里开始摸真实 CRUD 流程，卡住就去看页面里已有的相似写法（例如工单页的报工弹窗是完整示例）。
4. **L4**：`useTable` 建议先在自己的页面里把逻辑写散，再抽成函数，体会「为什么要抽」。
5. **L5**：每题写完对照该档的验收清单逐条勾，尤其是「边界」那几条。
