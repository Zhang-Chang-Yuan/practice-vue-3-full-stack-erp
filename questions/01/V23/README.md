# V23 按钮权限指令

> 期：`01` ｜ 出题范围：`questions/L5-advanced.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/directive/permission.js`（TODO V23）

**业务背景**
现在 `v-hasPermi="['erp:customer:add']"` 挂在「新增客户」和「报工」按钮上，但指令是空实现，任何角色都能看到按钮、都能点。
后端（真实项目里）会拦，但前端也该藏起来，否则用户点一次报一次 403。

**需求**
1. `mounted` / `updated` 钩子里读 `useUserStore()`，取 `hasPermi`。
2. `binding.value` 是权限数组，**只要有任意一个**满足就保留元素，否则 `el.parentNode.removeChild(el)`。
3. 兼容 `binding.value` 传字符串的情况（`v-hasPermi="'erp:customer:add'"`）。

**提示**
- 用 `v-if` 也能做，但指令的好处是「按钮写在模板里一眼能看到权限点」，团队约定问题。
- 移除用 `el.remove()` 更现代，`parentNode.removeChild` 兼容性更好，二选一。
- 指令里不能直接 `useUserStore()` 在模块顶层调用（此时 pinia 还没装），必须在钩子函数内部调。

**验收清单**
- [ ] admin 登录：两个按钮都可见
- [ ] sales 登录：新增客户可见、报工不可见
- [ ] finance 登录：两个都不可见
- [ ] 控制台改角色后刷新，按钮状态跟着变

**自查锚点**：全站挂 `v-hasPermi` 的按钮 2 个（客户新增、工单报工）；4 个角色 → 可见组合共 3 种。
