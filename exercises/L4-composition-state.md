# L4 · 提高（V16 ~ V19）

> 目标：把「复制粘贴出来的列表页逻辑」抽成可复用的组合式函数，把登录态放进 Pinia，把输入框的请求压住。
> 这一档是「从会写页面到会写项目」的分水岭：同样的功能，代码量应该下降而不是上升。

| 题号 | 标题 | 文件 | 预计用时 |
|---|---|---|---|
| V16 | useTable 组合式函数 | `src/composables/useTable.js` | 45 分钟 |
| V17 | 字典映射与标签 | `src/composables/useDict.js` | 20 分钟 |
| V18 | Pinia 用户状态 | `src/store/modules/user.js` | 35 分钟 |
| V19 | 防抖搜索 | `src/composables/useDebounce.js` | 20 分钟 |

---

## V16 useTable 组合式函数

**文件**：`src/composables/useTable.js`（四处 TODO：V16-1 ~ V16-4）

**业务背景**
客户、订单、工单、发票四个列表页，每个都写了 `loading` / `list` / `total` / `query` / `getList` / `handleQuery` / `resetQuery`，
复制粘贴了四遍，改一个 bug 要改四次。现在要抽成一个 `useTable(api, defaultQuery)`。
「经营分析」页底部的发票明细表已经在用它了——你写完它才有数据。

**需求**
1. **V16-1 `getList()`**：`loading=true` → `await api(query)` → 写 `list`/`total` → `finally` 关 loading；失败时 `ElMessage.error` 且 `list=[]`。
2. **V16-2 `handleQuery()`**：`pageNum=1` 后 `getList()`。
3. **V16-3 `resetQuery()`**：把 `query` 里除 `pageNum/pageSize` 外的字段恢复成 `defaultQuery` 的值（没有该字段就置 `undefined`），然后 `handleQuery()`。
4. **V16-4 分页**：`handleSizeChange(size)` 设 `pageSize`、`pageNum=1` 后查询；`handleCurrentChange(page)` 设 `pageNum` 后查询。

**提示**
- 后端返回 `{ rows, total }`（不是 `data`），别写成 `res.data.rows`。
- 重置不要用 `Object.keys(query).forEach(k => delete query[k])`，会把 `pageNum/pageSize` 一起删掉，`reactive` 对象删属性还会丢响应性。正确姿势：`Object.assign(query, { ...defaultQuery, pageNum: 1, pageSize: query.pageSize })`。
- `api` 是函数参数，`useTable(listArInvoice, { keyword: '' })` 这样传进来。
- 返回的对象必须是 `{ loading, list, total, query, getList, handleQuery, resetQuery, handleSizeChange, handleCurrentChange }`（页面已经按这个解构了）。

**验收清单**
- [ ] 经营分析页底部发票表出现 10 条数据、共 32 条
- [ ] 输入关键词「格蓝」回车 → 只剩该客户的发票
- [ ] 点重置 → 条件清空、回到 32 条
- [ ] 翻到第 2 页再改条件 → 回到第 1 页
- [ ] 后端停掉刷新 → 出现错误提示，表格空但不白屏

**自查锚点**：发票共 32 条，每页 10 → 4 页；第 1 页 10 行。

---

## V17 字典映射与标签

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

---

## V18 Pinia 用户状态

**文件**：`src/store/modules/user.js`（TODO V18-1 ~ V18-3）

**业务背景**
现在登录只是「调接口 → 弹一句成功」，token 没落盘，刷新就丢；顶栏永远显示「访客」；「退出登录」点了没用。
另外按钮权限需要按角色判断，先把 `hasPermi` 定下来。

**需求**
1. **V18-1 `login(form)`**：`await loginApi(form)` 成功后把 `token / nickname / role` 写入 `state` 和 localStorage（`setToken / setNickname / setRole`）。
2. **V18-2 `logout()`**：清空 `state`、`removeToken()`、清昵称与角色，然后 `router.push('/login')`。
3. **V18-3 `hasPermi(perm)`**：按角色返回布尔：
   | 角色 | 拥有权限 |
   |---|---|
   | `admin` | 全部 |
   | `sales` | `erp:customer:add` |
   | `finance` | `fi:invoice:export` |
   | `planner` | `mes:workOrder:report` |

**提示**
- `login` 的返回值是 `{ code, msg, data: { token, nickname, role } }`，赋值时注意层级。
- `code !== 200` 应该抛错（`throw new Error(res.msg)`），让登录页 catch 到并提示。
- `logout` 里拿 router 用 `import router from '@/router'`（store 里动态 import 也行，避免循环依赖）。
- `hasPermi` 目前返回 `true` 是为了让页面先跑起来；V23 的指令会调它。

**验收清单**
- [ ] 用 `wangfang / 123456` 登录 → 顶栏显示「王芳（销售）」
- [ ] F5 刷新后顶栏还是「王芳（销售）」，不用重新登录
- [ ] Application → Local Storage 里能看到 `erp-practice-token / -nickname / -role`
- [ ] 点「退出登录」→ 回到登录页，localStorage 清空
- [ ] 控制台 `useUserStore().hasPermi('erp:customer:add')` 在 sales 下为 true、finance 下为 false

**自查锚点**：4 个演示账号 admin/admin123、wangfang/123456、lichen/123456、zhaolei/123456；登录返回的 token 是 32 位 UUID。

---

## V19 防抖搜索

**文件**：`src/composables/useDebounce.js`（TODO V19），并在 `src/views/erp/customer/index.vue` 的 `handleKeywordInput` 里使用。

**业务背景**
客户搜索框是「输入即查询」，输「恒信汽配」4 个字打了 4 次接口，后端日志一片红。要改成停手 300ms 再查。

**需求**
1. 实现 `useDebounce(fn, delay = 300)`：每次调用先 `clearTimeout`，再 `setTimeout`，只有最后一次真正执行。
2. `onUnmounted` 时清掉定时器。
3. 客户页 `handleKeywordInput` 改成调防抖版本（保留回车立即查询的现有行为也可以，自己取舍并写进 README）。

**提示**
- 闭包变量 `timer` 要在函数外部声明（模板里已经留了 `let timer = null`）。
- 不要用 `setInterval`，也不要用 `watch` 代替——`@input` 事件已经是触发点了。
- 额外的常见需求是「回车立即执行、取消等待」，可以用 `debounced.cancel()` 暴露出去。

**验收清单**
- [ ] Network 面板：连续快速输入 5 个字符，只出现 1 次 `customer/list` 请求
- [ ] 停手 300ms 后请求才发出（有明显延迟感是正常的）
- [ ] 快速输入后立刻切到别的页面，控制台不报「组件已卸载仍 setState」类警告

**自查锚点**：输入「恒信」→ 1 次请求；请求参数里 `name=恒信`，返回 1 条。
