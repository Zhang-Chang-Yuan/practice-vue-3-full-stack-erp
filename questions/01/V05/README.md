# V05 加载态与空态

> 期：`01` ｜ 出题范围：`questions/L1-basics.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/views/mes/workOrder/index.vue`（TODO V05）

**业务背景**
车间网络慢，点进工单列表要愣 1~2 秒，期间表格一片空白，班长以为系统坏了；查一个不存在的工单时又只显示四个字「暂无数据」，容易被当成加载失败。

**需求**
1. 表格加 `v-loading="loading"`，加载时显示遮罩。
2. 空数据时用 `#empty` 插槽放 `el-empty`，文案「没有符合条件的工单」，`:image-size="80"`。
3. 查询按钮在 `loading` 时显示 loading 并禁用（防连点）。

**提示**
- `v-loading` 是 Element Plus 的指令，值传布尔即可，还可以传对象配文案：`v-loading="{ loading, text: '加载中…' }"`。
- `el-table` 的空插槽名叫 `empty`，别写成 `#nodata`。
- 按钮的 `:loading` 属性会自动禁用，不需要再写 `:disabled`。

**验收清单**
- [ ] 打开页面瞬间能看到加载遮罩（把 Network 调成 Slow 3G 更明显）
- [ ] 搜索一个不存在的工单号 → 显示 el-empty 图 + 文案
- [ ] 加载期间查询按钮转圈且点不动

**自查锚点**：工单共 24 条；搜 `MO9999` 应 0 条并出现空态；工单状态分布 = 已完工 10 / 生产中 6 / 待开工 4 / 已关闭 4。
