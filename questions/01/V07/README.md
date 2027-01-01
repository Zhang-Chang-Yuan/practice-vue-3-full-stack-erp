# V07 客户表单校验规则

> 期：`01` ｜ 出题范围：`questions/L2-intermediate.md` ｜ [返回题目索引](../../index.md)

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
