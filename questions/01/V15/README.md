# V15 查询参数与分页

> 期：`01` ｜ 出题范围：`questions/L3-intermediate.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/views/erp/salesOrder/index.vue`（TODO V15，`loadData`）

**业务背景**
订单列表的搜索框和日期控件都是摆设——因为 `loadData` 只传了 `pageNum/pageSize`。业务员选了半天状态，结果一点变化没有。

**需求**
1. `params = { pageNum, pageSize }`。
2. `keyword`、`status` 有值才带（空字符串/`undefined` 不要带，避免后端 `status=''` 匹配不到）。
3. `dateRange` 是 `['2026-01-01','2026-06-30']`，拆成 `beginDate` / `endDate`；清空时是 `null`，要判空。
4. 结果写 `rows` / `total`，`loading` 在 `finally` 复位。

**提示**
- 日期控件已配 `value-format="YYYY-MM-DD"`，拿到的就是字符串，不用自己格式化。
- 带参数前先 `const params = { pageNum: query.pageNum, pageSize: query.pageSize }`，再用 `if (query.status) params.status = query.status`，比写一堆三元清晰。
- 常见 bug：把 `dateRange[0]` 直接塞给后端但变量是 `null` → 前端报 "Cannot read properties of null"。用 `if (Array.isArray(dateRange.value) && dateRange.value.length === 2)`。

**验收清单**
- [ ] 状态选「已完成」→ 33 条
- [ ] 再加日期 2026-10-01 ~ 2026-10-31 → 4 条
- [ ] 关键词输「瑞芯」→ 只剩下瑞芯电子的订单
- [ ] 清空日期再查询 → 不再报错、回到全部 72 条

**自查锚点**：全部 72；已完成 33；已完成 + 2026-10 共 4 条；关键词「瑞芯」10 条。
