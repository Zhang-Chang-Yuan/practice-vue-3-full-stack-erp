# L5 · 精通（V20 ~ V24）

> 目标：能写「别人愿意用」的通用组件，能处理并发与失败，能导出文件，能做权限控制，能想到性能。
> 这一档的答案没有唯一解，验收看的是「行为对不对 + 边界有没有想到」，写完可以拿 README 的评分表自评。

| 题号 | 标题 | 文件 | 预计用时 |
|---|---|---|---|
| V20 | ECharts 组件封装 | `src/components/BaseChart/index.vue` | 50 分钟 |
| V21 | 看板并行取数与兜底 | `src/views/dashboard/index.vue` | 35 分钟 |
| V22 | 前端导出 CSV | `src/utils/download.js` + `src/views/fi/arInvoice/index.vue` | 40 分钟 |
| V23 | 按钮权限指令 | `src/directive/permission.js` | 30 分钟 |
| V24 | 页面缓存与性能 | `src/layout/index.vue` | 40 分钟 |

---

## V20 ECharts 组件封装

**文件**：`src/components/BaseChart/index.vue`（TODO V20）

**业务背景**
工作台和经营分析一共 4 张图。如果每个页面都写一遍 `echarts.init` / `setOption` / `resize` / `dispose`，
四个页面就是四份重复代码，而且最容易出两个经典 bug：切页面报 "Initialize failed: invalid dom"、窗口缩放图不变形。

**需求**
把 `BaseChart` 做成一个「给 option 就出图」的组件：
1. 渲染真实容器（替换掉现在的 `el-empty`）。
2. `onMounted` 初始化实例并 `setOption(props.option)`。
3. `watch(() => props.option, ...)` 深度监听，option 变就重设（父组件的 computed 数据到了才画）。
4. 监听窗口 resize（或 `ResizeObserver` 监听容器）→ `chart.resize()`。
5. `onBeforeUnmount`：移除监听 + `chart.dispose()`。
6. 支持 `loading` prop：`chart.showLoading()/hideLoading()`（可选，但推荐）。

**提示**
- `echarts.init(dom)` 时 dom 必须有宽高；父容器高度由 `height` prop 控制，别写死 0。
- 一定要 `dispose()`，否则切页面次数多了内存里堆一堆实例。
- `setOption(opt, true)` 第二个参数 `notMerge=true`，避免上一次的 series 残留。
- 想更严谨可用 `ResizeObserver`，比 `window.resize` 更准（侧边栏折叠也能触发）。

**验收清单**
- [ ] 工作台「近 6 个月销售趋势」出折线图（做完 V21 才有数据）
- [ ] 经营分析「客户销售额 TOP 5」横向柱状图、「物料分类占比」饼图正常
- [ ] 拖动浏览器窗口宽度，图表跟着变（不是被裁切）
- [ ] 在三个页面之间来回切 10 次，控制台无报错、无内存告警
- [ ] 折叠/展开侧边栏后图表不挤压变形（加分项）

**自查锚点**：全站共 4 个图表实例（工作台 2 + 经营分析 2）；切页面后 `echarts.getInstanceByDom` 不应残留旧实例。

---

## V21 看板并行取数与兜底

**文件**：`src/views/dashboard/index.vue`（TODO V21，`loadData`）

**业务背景**
工作台现在只拉了 KPI，趋势图和工单状态图永远是空的；而且三个接口是串行 `await`，网络慢的时候白屏 3 秒。
更糟的是后端一挂，整个页面直接报错白屏。

**需求**
1. 三个接口（`getKpi` / `getSalesTrend` / `getWorkOrderStatus`）**并行**发出。
2. 用 `Promise.allSettled`：某一个失败不影响其它两块展示。
3. 失败时 `ElMessage.error` 提示哪块没拿到，并且**保留上一次的数据**（不要清空成 0）。
4. `loading` 在 `finally` 关。

**提示**
- `allSettled` 返回 `[{status:'fulfilled', value}, {status:'rejected', reason}]`，按下标取值，或用 `result.map(r => r.status === 'fulfilled' ? r.value : null)`。
- `Promise.all` 只要一个 reject 就整体 reject——工作台这种「拼装页」不适合用 `all`。
- 首次加载失败时卡片显示 `--`（靠 V01 的 `displayValue`），不要显示 `0`，0 会被误读成「业务真的没销售」。

**验收清单**
- [ ] 正常情况：4 张卡片 + 2 张图都有数据
- [ ] Network 里三个请求几乎同时发出（Waterfall 起点对齐）
- [ ] 停掉后端再刷新：页面不白屏、有错误提示、卡片 `--`
- [ ] 只让 `/bi/salesTrend` 失败（临时改错 URL）：KPI 卡片和饼图仍然正常

**自查锚点**：KPI 真值 = 销售 27,747,133.40 / 72 单 / 应收 9,827,697.29 / 逾期 7,801,114.41 / 完成率 66.1% / 在制 10；
趋势 6 个月 `2026-07 ~ 2026-12`（945,888.40 / 996,405.60 / 1,381,335.00 / 4,194,715.90 / 2,842,886.20 / 1,145,722.60）；
工单状态 已完工 10 / 生产中 6 / 待开工 4 / 已关闭 4。

---

## V22 前端导出 CSV

**文件**：`src/utils/download.js`（TODO V22-1）+ `src/views/fi/arInvoice/index.vue`（TODO V22-2）

**业务背景**
财务每月要把应收账龄导出来发给老板。后端没做导出接口，前端自己生成 CSV 就够——但一定要解决中文乱码和「逗号把列撑开」两个坑。

**需求**
1. **`exportCsv(rows, columns, filename)`**：
   - 表头 = `columns.map(c => c.label).join(',')`
   - 每行 = `columns.map(c => rows[i][c.prop])`，值处理：`null/undefined → ''`；含 `,` `"` `\n` 的字段用双引号包裹，内部 `"` 转义成 `""`
   - 行分隔 `\r\n`
   - **开头加 `\ufeff`（BOM）**
   - `Blob` → `URL.createObjectURL` → 造 `<a download>` 点击 → `revokeObjectURL`
2. **发票页导出按钮**：传当前 `rows`、已有 `columns`、文件名 `应收账龄_YYYY-MM-DD`。
3. 在 README 里说明：导出的是「本页」还是「全部」，为什么这么选。

**提示**
- BOM 是 Excel 识别 UTF-8 的关键，`new Blob([content])` 里 content 第一个字符就是 `\ufeff`。
- `revokeObjectURL` 要放在 `a.click()` 之后，太早撤销会下载失败。
- 数字列可以不格式化（导出原始值方便二次计算），也可以在导出前 `toFixed(2)`，看你给财务的定位。
- 导出「全部」的话需要再请求一次 `pageSize=999` 的接口，注意后端 `pageSize` 上限是 200。

**验收清单**
- [ ] 点「导出 CSV」得到 `应收账龄_2026-12-27.csv`
- [ ] Excel 打开中文不乱码
- [ ] 含逗号的客户名（如「美的佳电器」没有逗号——自己造一条测试数据验证）不会把列撑歪
- [ ] 行数 = 表格当前页行数（10），列数 = 8

**自查锚点**：默认导出 10 行 × 8 列；发票总数 32（已收清 8 / 部分收款 10 / 未收款 14）；逾期未收发票 19 条。

---

## V23 按钮权限指令

**文件**：`src/directive/permission.js`（TODO V23）

**业务背景**
现在 `v-hasPermi="['erp:customer:add']"` 挂在「新增客户」和「报工」按钮上，但指令是空实现，任何角色都能看到按钮、都能点。
后端（真实项目里）会拦，但前端也该藏起来，否则用户点一次报一次 403。

**需求**
1. `mounted` / `updated` 钩子里读 `useUserStore()`，取 `hasPermi`。
2. `binding.value` 是权限数组，**只要有任意一个**满足就保留元素，否则 `el.parentNode.removeChild(el)`。
3. 兼容 `binding.value` 传字符串的情况（`v-hasPermi="'erp:customer:add'"`）。

**提示**
- 用 `v-if` 也能做，但指令的好处是「按钮写在模板里一眼能看到权限点」，团队约定问题。
- 移除用 `el.remove()` 更现代，`parentNode.removeChild` 兼容性更好，二选一。
- 指令里不能直接 `useUserStore()` 在模块顶层调用（此时 pinia 还没装），必须在钩子函数内部调。

**验收清单**
- [ ] admin 登录：两个按钮都可见
- [ ] sales 登录：新增客户可见、报工不可见
- [ ] finance 登录：两个都不可见
- [ ] 控制台改角色后刷新，按钮状态跟着变

**自查锚点**：全站挂 `v-hasPermi` 的按钮 2 个（客户新增、工单报工）；4 个角色 → 可见组合共 3 种。

---

## V24 页面缓存与性能

**文件**：`src/layout/index.vue`（TODO V24）

**业务背景**
客户列表翻到第 2 页，去工单看一眼再回来——页码、滚动位置、查询条件全丢了。
但反过来，如果粗暴地把所有页面都缓存，改了数据回来看见的还是旧数据，业务员会更抓狂。

**需求**
1. 用 `<router-view v-slot="{ Component }">` + `<keep-alive :include="cachedViews">` 包住页面。
2. `cachedViews` 从路由表里筛：`meta.keepAlive === true` 的路由 `name` 集合（客户、订单、工单三个列表页打开 `keepAlive`）。
3. 被缓存页面里用 `onActivated` 决定刷新策略：例如客户列表只在「从详情页返回」时刷新，从别的菜单进来不刷新。
4. 在 README 里写清你的刷新策略和理由。

**提示**
- `keep-alive` 的 `include` 匹配的是**组件 name**，而路由的 `name` 和组件 name 不一定相同。
  `<script setup>` 里没有显式 name，可以 `defineOptions({ name: 'Customer' })`（Vue 3.3+）让两者对齐。
- `onActivated` 在首次挂载后也会触发一次，注意别让首屏请求发两遍。
- 别忘了 `detail` 页不要进缓存（每次都是不同的 id）。

**验收清单**
- [ ] 客户列表翻到第 2 页 → 切到工单 → 切回客户，仍在第 2 页
- [ ] 新增一个客户后返回列表，能看到新数据（说明刷新策略生效）
- [ ] 订单详情页不会被缓存成上一张单
- [ ] 切换 10 次页面，Network 里客户列表不是每次都请求

**自查锚点**：缓存页面 3 个（Customer / SalesOrder / WorkOrder）；详情页、工作台不进缓存。
