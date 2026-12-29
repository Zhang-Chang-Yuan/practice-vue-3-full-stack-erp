# L3 · 进阶（V11 ~ V15）

> 目标：会封请求、会配路由、会做路由守卫、会做详情页、会把「搜索框 + 分页」的参数正确拼给后端。
> 这一档做的是「页面能连上后端并且不出错」的工程细节，也是面试最爱问的：拦截器里都干了什么、路由守卫怎么防止未登录访问。

| 题号 | 标题 | 文件 | 预计用时 |
|---|---|---|---|
| V11 | axios 封装与拦截器 | `src/utils/request.js` | 30 分钟 |
| V12 | 客户 API 模块 | `src/api/customer.js` | 20 分钟 |
| V13 | 路由守卫 | `src/router/index.js` | 25 分钟 |
| V14 | 订单详情页 | `src/views/erp/salesOrder/detail.vue` | 40 分钟 |
| V15 | 查询参数与分页 | `src/views/erp/salesOrder/index.vue` | 30 分钟 |

> 依赖链：V13 需要 token，token 要靠 V18-1 落盘（或手动 `localStorage.setItem('erp-practice-token','abc')` 临时绕过）。
> V09 依赖 V12。V14 的「双击进详情」入口是列表页已实现的 `goDetail()`。

---

## V11 axios 封装与拦截器

**文件**：`src/utils/request.js`（TODO V11-1、V11-2）

**业务背景**
现在每个页面自己 try/catch，401 只会打印一句 "Request failed with status code 401"，用户完全不知道发生了什么。更糟的是：后端其实不校验 token，但真实项目一上就要，练习阶段先把口子留好。

**需求**
1. **V11-1 请求拦截器**：有 token 就往 `config.headers['Authorization']` 写 `Bearer <token>`；没有 token 不要写空头。
2. **V11-2 响应错误拦截**（`error` 分支）：
   - `error.code === 'ECONNABORTED'` 或 message 含 `timeout` → `ElMessage.error('请求超时，请稍后重试')`
   - 没有 `error.response` → `ElMessage.error('后端未启动或网络异常')`
   - `status === 401` → `removeToken()` + 跳 `/login`
   - 其余 → 优先用 `error.response.data.msg`，否则 `请求失败`
3. 错误继续 `Promise.reject(error)`，别吞掉，否则页面不知道失败了。

**提示**
- 真实项目 token 名可能是 `Admin-Token`，这里用 `Authorization` 更通用。
- 跳登录不要用 `window.location.href`（整页刷新，状态全丢），用 `router` 实例——在 `request.js` 里直接 `import router from '@/router'` 会有循环依赖风险，稳妥做法是 `window.location.hash = '#/login'`，或者把跳转放到守卫里靠 401 标记。你选一种，并在 README 写理由。
- `error.response` 不存在 = 请求根本没到服务器（跨域被拦、后端没起、断网）。

**验收清单**
- [ ] 手动 `localStorage.setItem('erp-practice-token','test123')` 后刷新，Network 里请求头带 `Authorization: Bearer test123`
- [ ] 清掉 token 后请求头里没有 `Authorization`
- [ ] 把后端 kill 掉刷新页面 → 弹出「后端未启动或网络异常」，控制台没有未捕获的红色异常
- [ ] 把 axios 超时临时改成 1ms → 弹出「请求超时」

**自查锚点**：本文件只有 2 处 TODO；改完 `request.js` 不影响任何页面的现有请求（所有接口仍 200）。

---

## V12 客户 API 模块

**文件**：`src/api/customer.js`（TODO V12，4 个方法）

**业务背景**
`listCustomer` 已经写好了，是模板。增删改三个接口后端都有，前端却没封装，导致 V09 提交不了。

**需求**
```js
getCustomer(id)       → GET    /customer/{id}
addCustomer(data)     → POST   /customer
updateCustomer(data)  → PUT    /customer
delCustomer(id)       → DELETE /customer/{id}
```
全部 `return request({ url, method, data/params })`，风格跟 `listCustomer` 一致。

**提示**
- 路径参数用模板字符串：`` url: `/customer/${id}` ``。
- POST/PUT 的体用 `data`，GET 的查询条件用 `params`——这是 axios 的坑，写反了后端收不到参数（GET 用 data 会被塞进 body，服务端读不到）。
- 方法名 `method: 'delete'` 小写即可。

**验收清单**
- [ ] `getCustomer(1)` 在浏览器控制台能拿到恒信汽配的数据
- [ ] `addCustomer({...})` 能新增（注意后端会校验编码唯一）
- [ ] 这四个方法写完后，V09 的提交能跑通

**自查锚点**：`GET /api/customer/1` 返回 `code:200`，`data.name = 恒信汽配`。

---

## V13 路由守卫

**文件**：`src/router/index.js`（TODO V13）

**业务背景**
现在不登录直接输 `#/fi/arInvoice` 也能进，财务数据裸奔。产品要求：未登录一律踢回登录页，登录后访问登录页自动回工作台，并且浏览器标签页标题要跟着页面变。

**需求**
`router.beforeEach` 里：
1. 设置 `document.title = (to.meta.title ? to.meta.title + ' - ' : '') + 'ERP 练习台'`
2. 没有 token 且 `to.path !== '/login'` → `next('/login')`
3. 有 token 且 `to.path === '/login'` → `next('/dashboard')`
4. 其余 `next()`

**提示**
- token 从 `@/utils/auth` 的 `getToken()` 取，别直接读 localStorage（键名散落各处以后会改）。
- 白名单思维：以后可以做成 `const whiteList = ['/login']`，但本题只要上面 4 条。
- 守卫里不要写 `next(false)`，否则页面卡死。

**验收清单**
- [ ] 清掉 token 后访问 `#/erp/customer` → 跳到 `#/login`
- [ ] 登录成功后回到 `#/dashboard`
- [ ] 已登录状态手动访问 `#/login` → 自动回工作台
- [ ] 切换到「应收发票」页，浏览器标签显示「应收发票 - ERP 练习台」

**自查锚点**：清空 localStorage 后首次打开任意业务页，最终 URL 一定是 `#/login`。

---

## V14 订单详情页

**文件**：`src/views/erp/salesOrder/detail.vue`（TODO V14）

**业务背景**
业务员在列表双击一行，应该看到这张单的抬头（客户、日期、状态、金额）+ 行项目。现在详情页只弹了句「TODO V14」，刷新就丢。

**需求**
1. 用 `useRoute()` 取 `route.params.id`（**字符串**，记得 `Number()`）。
2. 调 `getSalesOrder(id)`，返回结构是 `{ code, msg, data: { order, items } }`。
3. 抬头用 `el-descriptions`（模板已给），行项目用 `el-table`（模板已给），把 `order` / `items` 赋值即可。
4. 加 loading；订单不存在（后端 500 + msg）时 `ElMessage.error` 并保留空态。
5. 按 F5 刷新详情页仍能正常加载（这证明你用的是路由参数，不是上一个页面的内存数据）。

**提示**
- `route.params.id` 是 `"1"`，后端 `@PathVariable Long` 要数字，不转会 400。
- 接口返回的是 `res.data`（拦截器已经把 `response.data` 剥了一层），所以 `const { order, items } = res.data`。
- 行金额合计可以用已有的 `itemTotal` 计算属性（模板里没用到，你决定要不要加到页面上）。

**验收清单**
- [ ] 双击订单 `SO20260318001` → 详情页抬头显示客户「联创电子」、日期 2026-03-18、金额 805,152.00 元
- [ ] 行项目 2 行，物料名称不为空
- [ ] 当前页 F5 刷新，数据还在
- [ ] 手改 URL 成 `detail/9999` → 弹出「订单不存在：9999」，页面不白屏

**自查锚点**：订单 id=1 → `SO20260318001`，客户「联创电子」，2 个行项目，行金额合计 = 805,152.00。

---

## V15 查询参数与分页

**文件**：`src/views/erp/salesOrder/index.vue`（TODO V15，`loadData`）

**业务背景**
订单列表的搜索框和日期控件都是摆设——因为 `loadData` 只传了 `pageNum/pageSize`。业务员选了半天状态，结果一点变化没有。

**需求**
1. `params = { pageNum, pageSize }`。
2. `keyword`、`status` 有值才带（空字符串/`undefined` 不要带，避免后端 `status=''` 匹配不到）。
3. `dateRange` 是 `['2026-01-01','2026-06-30']`，拆成 `beginDate` / `endDate`；清空时是 `null`，要判空。
4. 结果写 `rows` / `total`，`loading` 在 `finally` 复位。

**提示**
- 日期控件已配 `value-format="YYYY-MM-DD"`，拿到的就是字符串，不用自己格式化。
- 带参数前先 `const params = { pageNum: query.pageNum, pageSize: query.pageSize }`，再用 `if (query.status) params.status = query.status`，比写一堆三元清晰。
- 常见 bug：把 `dateRange[0]` 直接塞给后端但变量是 `null` → 前端报 "Cannot read properties of null"。用 `if (Array.isArray(dateRange.value) && dateRange.value.length === 2)`。

**验收清单**
- [ ] 状态选「已完成」→ 33 条
- [ ] 再加日期 2026-10-01 ~ 2026-10-31 → 4 条
- [ ] 关键词输「瑞芯」→ 只剩下瑞芯电子的订单
- [ ] 清空日期再查询 → 不再报错、回到全部 72 条

**自查锚点**：全部 72；已完成 33；已完成 + 2026-10 共 4 条；关键词「瑞芯」10 条。
