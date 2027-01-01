# V16 useTable 组合式函数

> 期：`01` ｜ 出题范围：`questions/L4-composition-state.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/composables/useTable.js`（四处 TODO：V16-1 ~ V16-4）

**业务背景**
客户、订单、工单、发票四个列表页，每个都写了 `loading` / `list` / `total` / `query` / `getList` / `handleQuery` / `resetQuery`，
复制粘贴了四遍，改一个 bug 要改四次。现在要抽成一个 `useTable(api, defaultQuery)`。
「经营分析」页底部的发票明细表已经在用它了——你写完它才有数据。

**需求**
1. **V16-1 `getList()`**：`loading=true` → `await api(query)` → 写 `list`/`total` → `finally` 关 loading；失败时 `ElMessage.error` 且 `list=[]`。
2. **V16-2 `handleQuery()`**：`pageNum=1` 后 `getList()`。
3. **V16-3 `resetQuery()`**：把 `query` 里除 `pageNum/pageSize` 外的字段恢复成 `defaultQuery` 的值（没有该字段就置 `undefined`），然后 `handleQuery()`。
4. **V16-4 分页**：`handleSizeChange(size)` 设 `pageSize`、`pageNum=1` 后查询；`handleCurrentChange(page)` 设 `pageNum` 后查询。

**提示**
- 后端返回 `{ rows, total }`（不是 `data`），别写成 `res.data.rows`。
- 重置不要用 `Object.keys(query).forEach(k => delete query[k])`，会把 `pageNum/pageSize` 一起删掉，`reactive` 对象删属性还会丢响应性。正确姿势：`Object.assign(query, { ...defaultQuery, pageNum: 1, pageSize: query.pageSize })`。
- `api` 是函数参数，`useTable(listArInvoice, { keyword: '' })` 这样传进来。
- 返回的对象必须是 `{ loading, list, total, query, getList, handleQuery, resetQuery, handleSizeChange, handleCurrentChange }`（页面已经按这个解构了）。

**验收清单**
- [ ] 经营分析页底部发票表出现 10 条数据、共 32 条
- [ ] 输入关键词「格蓝」回车 → 只剩该客户的发票
- [ ] 点重置 → 条件清空、回到 32 条
- [ ] 翻到第 2 页再改条件 → 回到第 1 页
- [ ] 后端停掉刷新 → 出现错误提示，表格空但不白屏

**自查锚点**：发票共 32 条，每页 10 → 4 页；第 1 页 10 行。
