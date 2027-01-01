# V21 看板并行取数与兜底

> 期：`01` ｜ 出题范围：`questions/L5-advanced.md` ｜ [返回题目索引](../../index.md)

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
