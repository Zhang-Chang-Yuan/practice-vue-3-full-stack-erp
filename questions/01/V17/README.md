# V17 字典映射与标签

> 期：`01` ｜ 出题范围：`questions/L4-composition-state.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/composables/useDict.js`（TODO V17-1、V17-2）

**业务背景**
后端存的是中文枚举值（`已完成`、`部分收款`），前端要按值显示颜色。现在所有 `el-tag` 都是灰色，
因为 `typeOf` 永远返回 `info`，`labelOf` 直接回显原值。字典数据 `DICTS` 已经写好了，你只差两个查找函数。

**需求**
1. `labelOf(value)`：在 `DICTS[name]` 里按 `value` 找 `label`；找不到返回 `value` 本身（保证不显示空白）。
2. `typeOf(value)`：找 `type`；找不到返回 `'info'`。

**提示**
- 注意类型：客户状态字典的 `value` 是数字 `1/0`，用 `===` 比较没问题；但后端如果返回字符串 `"1"` 就会匹配失败——练习里后端返回数字，先按数字写，进阶可以写成宽松比较并说明原因。
- `options` 已经是 computed，你的两个函数直接读 `DICTS[name]` 就行，不必再包 computed。
- 这两个函数会被模板里反复调用（每个 cell 都调），数据量小无所谓；数据量大时应该先 map 成字典对象 `{ [value]: item }` 再 O(1) 查。可以顺手做，并在 README 写一句。

**验收清单**
- [ ] 订单列表「已完成」是绿色 tag，「已取消」是红色
- [ ] 工单「生产中」蓝色、「已完工」绿色
- [ ] 发票「未收款」红色、「已收清」绿色
- [ ] 客户状态 `0` 显示「已停用」灰色

**自查锚点**：4 个字典（orderStatus 5 项 / workOrderStatus 4 项 / invoiceStatus 3 项 / customerStatus 2 项）。
