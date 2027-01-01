# V10 工单进度与状态

> 期：`01` ｜ 出题范围：`questions/L2-intermediate.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/views/mes/workOrder/index.vue`（TODO V10，进度列）

**业务背景**
生产例会投屏看工单，现在「生产进度」列是灰字「60 / 500（TODO V10）」，老板要的是能一眼看出哪张单快完了、哪张单还早。

**需求**
1. 用 `el-progress` 展示 `doneQty / planQty`：
   - `percentage` 取整数、范围 0~100（`doneQty > planQty` 也不能超过 100）
   - 100% 时 `status="success"`，< 30% 时 `status="exception"`，其余默认蓝
2. 进度条旁边放状态 `el-tag`：`:type="dict.typeOf(row.status)"`，内容 `dict.labelOf(row.status)`。
3. 计划数为 0 时不能除零（显示 0%）。

**提示**
- `el-progress` 的 `:percentage` 只接受 0~100 的数字，传 120 会报 warning。
- 百分比：`Math.min(100, Math.round((done / plan) * 100)) || 0`。
- 想更紧凑可以用 `:stroke-width="14" text-inside`。

**验收清单**
- [ ] 「已完工」工单进度条满格且变绿
- [ ] 计划 500、完工 60 的工单显示 12%
- [ ] 完工 0 的工单显示 0%，进度条不出现异常宽度
- [ ] 状态标签颜色按字典变化（依赖 V17）

**自查锚点**：24 条工单里「已完工」10 条全部 100%；「生产中」6 条百分比在 20%~80% 之间；「待开工」4 条为 0%。
