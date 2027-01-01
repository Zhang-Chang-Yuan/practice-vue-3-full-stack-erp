# V14 订单详情页

> 期：`01` ｜ 出题范围：`questions/L3-intermediate.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/views/erp/salesOrder/detail.vue`（TODO V14）

**业务背景**
业务员在列表双击一行，应该看到这张单的抬头（客户、日期、状态、金额）+ 行项目。现在详情页只弹了句「TODO V14」，刷新就丢。

**需求**
1. 用 `useRoute()` 取 `route.params.id`（**字符串**，记得 `Number()`）。
2. 调 `getSalesOrder(id)`，返回结构是 `{ code, msg, data: { order, items } }`。
3. 抬头用 `el-descriptions`（模板已给），行项目用 `el-table`（模板已给），把 `order` / `items` 赋值即可。
4. 加 loading；订单不存在（后端 500 + msg）时 `ElMessage.error` 并保留空态。
5. 按 F5 刷新详情页仍能正常加载（这证明你用的是路由参数，不是上一个页面的内存数据）。

**提示**
- `route.params.id` 是 `"1"`，后端 `@PathVariable Long` 要数字，不转会 400。
- 接口返回的是 `res.data`（拦截器已经把 `response.data` 剥了一层），所以 `const { order, items } = res.data`。
- 行金额合计可以用已有的 `itemTotal` 计算属性（模板里没用到，你决定要不要加到页面上）。

**验收清单**
- [ ] 双击订单 `SO20260318001` → 详情页抬头显示客户「联创电子」、日期 2026-03-18、金额 805,152.00 元
- [ ] 行项目 2 行，物料名称不为空
- [ ] 当前页 F5 刷新，数据还在
- [ ] 手改 URL 成 `detail/9999` → 弹出「订单不存在：9999」，页面不白屏

**自查锚点**：订单 id=1 → `SO20260318001`，客户「联创电子」，2 个行项目，行金额合计 = 805,152.00。
