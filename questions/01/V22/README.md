# V22 前端导出 CSV

> 期：`01` ｜ 出题范围：`questions/L5-advanced.md` ｜ [返回题目索引](../../index.md)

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
