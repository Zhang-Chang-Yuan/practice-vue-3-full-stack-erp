# V09 新增/编辑提交

> 期：`01` ｜ 出题范围：`questions/L2-intermediate.md` ｜ [返回题目索引](../../index.md)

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
