# L2 · 进阶（V06 ~ V10）

> 目标：会把表单和表格连起来——查询条件、校验、提交、分页组件、状态渲染。
> 这一档开始涉及「组件之间怎么通信」和「表单校验怎么写」，是日常 CRUD 页面 80% 的工作量所在。

| 题号 | 标题 | 文件 | 预计用时 |
|---|---|---|---|
| V06 | 查询条件与重置 | `src/views/erp/customer/index.vue` | 25 分钟 |
| V07 | 客户表单校验规则 | `src/views/erp/customer/index.vue` | 25 分钟 |
| V08 | 分页组件封装 | `src/components/Pagination/index.vue` | 35 分钟 |
| V09 | 新增/编辑提交 | `src/views/erp/customer/index.vue` | 30 分钟 |
| V10 | 工单进度与状态 | `src/views/mes/workOrder/index.vue` | 25 分钟 |

> 依赖提醒：V09 依赖 V12（客户增删改接口）；V02 的状态颜色依赖 V17。依赖没做只会"效果不全"，不会报错。

---

## V06 查询条件与重置

**文件**：`src/views/erp/customer/index.vue`（TODO V06-1、V06-2、V06-3）

**业务背景**
客户列表现在只能按名称模糊搜。业务员抱怨：「我想看新能源行业里还在合作的客户，得自己一页页翻。」

**需求**
1. **V06-1 行业下拉**：`el-select` + `v-for` 渲染 `INDUSTRIES`（汽车零部件 / 电子制造 / 家电装配 / 机械装备 / 新能源），带 `clearable`，`@change` 时重新查询。
2. **V06-2 状态下拉**：选项来自 `useDict('customerStatus').options`，值为 `1` / `0`。
3. **V06-3 重置**：`handleReset()` 把 `name` / `industry` / `status` 清空、`pageNum` 归 1，再查一次。

**提示**
- `clearable` 清空后 `v-model` 会变成 `''`（el-select）或 `undefined`，后端 `if` 判断用的是 `!= null and != ''`，两种都能接受。
- 重置不是「只清 UI」，必须重新请求一次，否则表格还挂着旧结果。
- 查询前把 `pageNum` 置 1 是硬规矩：搜到 3 条结果却停在第 5 页，会看到空表。

**验收清单**
- [ ] 选「新能源」→ 表格只剩新能源客户
- [ ] 再叠加状态「已停用」→ 结果为空（新能源里没有停用客户）
- [ ] 点重置 → 条件清空、回到 12 条
- [ ] 在第 2 页改条件 → 回到第 1 页

**自查锚点**：全部 12 条；新能源 2 条（新元能源、光储科技）；已停用 1 条（安泰汽配，行业为汽车零部件）；「新能源 + 已停用」= 0 条。

---

## V07 客户表单校验规则

**文件**：`src/views/erp/customer/index.vue`（TODO V07，`rules` 对象）

**业务背景**
现在新增客户只校验了编码和名称。上周有人把手机号填成「123」，还有人信用额度填了负数，财务在对账单上直接骂人。

**需求**
在 `rules` 里补齐：
| 字段 | 规则 |
|---|---|
| `industry` | 必选 |
| `phone` | 必填 + 正则 `/^1[3-9]\d{9}$/`，提示「手机号格式不正确」 |
| `creditLimit` | 必填、`type: 'number'`、大于 0（`min: 1`） |
| `salesman` | 必填 |
| `status` | 必填 |

**提示**
- 数字字段的校验必须写 `type: 'number'`，否则 `el-input-number` 给的数字会被当成字符串比较，`min` 不生效。
- 正则校验用 `{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }`。
- 想验证「提交时拦截」而不是「失焦才提示」，把 `trigger` 写成 `['blur', 'change']` 或干脆不写（默认全触发）。

**验收清单**
- [ ] 行业留空点「确定」→ 行业下方出现红字，弹窗不关闭
- [ ] 手机号填 `12345678901` → 提示格式不正确；填 `13800138000` → 通过
- [ ] 信用额度清空 → 提示必填；填 0 → 不通过
- [ ] 全部填对 → 校验通过（随后会卡在 TODO V09，这是正常的）

**自查锚点**：本页共 6 条新增规则（industry / phone / creditLimit / salesman / status + 原有 code/name 两条不动）。

---

## V08 分页组件封装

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

---

## V09 新增/编辑提交

**文件**：`src/views/erp/customer/index.vue`（TODO V09，`submitForm`）

**业务背景**
弹窗能填、能校验，但点「确定」只弹一句「TODO V09」。销售等着录新客户。

**需求**
1. `await formRef.value.validate()`，不通过直接 return（`validate()` 失败会 reject，用 `.catch(() => false)` 或 try/catch）。
2. `form.id` 有值 → `updateCustomer(form)`；没有 → `addCustomer(form)`。
3. 成功：`ElMessage.success`、关弹窗、`getList()` 刷新。
4. 失败：把后端 `msg` 显示出来（客户编码重复时后端返回「客户编码已存在：C1013」）。
5. `submitting` 在 `finally` 里复位。

**提示**
- 后端返回体是 `{ code, msg, data }`，`code !== 200` 时 axios 不会 reject（HTTP 200），需要你判断 `res.code`。本项目约定：`code !== 200` 视为失败。
- 错误信息位置：`e.response?.data?.msg`（HTTP 500 时）或 `res.msg`（业务失败时），两种都要兜。
- 关闭弹窗后 `form` 要重置（`openDialog()` 里已经用 `Object.assign(form, defaultForm(), row || {})` 做了，别在 submit 里重复写）。

**验收清单**
- [ ] 新增 `C1099 / 测试客户` → 列表出现该客户，共 13 条
- [ ] 再新增一次同样的编码 → 提示「客户编码已存在」
- [ ] 编辑「恒信汽配」把业务员改成「周涛」→ 列表立即更新
- [ ] 提交过程中按钮转圈，不能连点两次

**自查锚点**：新增成功后总数从 12 变 13；删除那 1 条恢复成 12（自测完记得清理）。

---

## V10 工单进度与状态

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
