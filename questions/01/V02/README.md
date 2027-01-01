# V02 客户表格的列

> 期：`01` ｜ 出题范围：`questions/L1-basics.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/views/erp/customer/index.vue`（三处 TODO：V02-1、V02-2、V02-3）

**业务背景**
客户主数据列表现在只有编码、名称、行业、联系人、电话、业务员六列。销售总监要的三样东西没有：
信用额度（要看万元级数字）、客户状态（要一眼分红绿）、操作按钮（要能改）。

**需求**
1. **V02-1 信用额度列**：`prop="creditLimit"`，表头「信用额度(元)」，右对齐，千分位 + 2 位小数（`3,500,000.00`）。
2. **V02-2 状态列**：用 `el-tag`，`:type="dict.typeOf(row.status)"`，内容 `dict.labelOf(row.status)`。
   字典数据：`1` 合作中（success）、`0` 已停用（info）。
3. **V02-3 操作列**：宽 140，`fixed="right"`，两个 `el-button link`：
   - 编辑 → `openDialog(row)`
   - 删除 → `handleDelete(row)`（内部已有 `ElMessageBox.confirm`）

**提示**
- 自定义列内容用插槽：`<template #default="{ row }">...</template>`。
- `dict.typeOf` / `dict.labelOf` 本身是 TODO V17，没做之前 tag 全是灰色、文字是原始值——这是预期的，别以为是你的列写错了。
- 删除按钮加 `type="danger"` 更符合习惯。

**验收清单**
- [ ] 表格出现「信用额度(元)」「状态」「操作」三列
- [ ] 第一页第一行额度显示 `3,500,000.00`
- [ ] 「安泰汽配」的状态显示「已停用」
- [ ] 点编辑，弹窗里带出了这行的数据

**自查锚点**：客户共 12 条（第一页 10 条）；停用客户 1 家（安泰汽配）；额度最大值 `3,500,000.00`。
