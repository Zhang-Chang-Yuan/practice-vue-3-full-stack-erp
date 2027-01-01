# V08 分页组件封装

> 期：`01` ｜ 出题范围：`questions/L2-intermediate.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/components/Pagination/index.vue`（TODO V08）

**业务背景**
四个列表页都要分页，不能每个页面抄一遍 `el-pagination`。项目里已有 `<Pagination v-model:page="query.pageNum" v-model:limit="query.pageSize" :total="total" @pagination="getList" />` 的调用方，你要把组件本体写出来。

**需求**
1. 用 `el-pagination`，`layout="total, sizes, prev, pager, next, jumper"`。
2. props：`total`、`page`、`limit`、`pageSizes`（默认 `[10,20,50]`）。
3. 事件顺序必须是：**先** `emit('update:page', 新页)` / `emit('update:limit', 新条数)`，**再** `emit('pagination')`。
4. `total <= limit` 时可以隐藏（自己决定，并在 README 里写一句理由）。

**提示**
- `el-pagination` 的 `current-page` / `page-size` 用 `.sync` 是老写法，Vue 3 里用 `v-model:current-page` 和 `v-model:page-size`，或者手动 :current-page + @current-change。
- 顺序为什么重要：父组件的 `getList()` 读的是 `query.pageNum`，如果先发 `pagination` 再更新 page，请求的还是旧页码。
- 别忘了 `:page-sizes` 和 `:total`。

**验收清单**
- [ ] 客户列表底部出现「共 12 条」，能点第 2 页
- [ ] 第 2 页显示 2 条（12 条数据 / 每页 10）
- [ ] 切换「10 条/页 → 20 条/页」后，页码回到 1、显示 12 条
- [ ] 工单、订单、发票三个页面同样生效（组件是复用的）

**自查锚点**：客户 12 条 → 每页 10 时共 2 页；订单 72 条 → 8 页；工单 24 条 → 3 页；发票 32 条 → 4 页。
