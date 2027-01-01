# V13 路由守卫

> 期：`01` ｜ 出题范围：`questions/L3-intermediate.md` ｜ [返回题目索引](../../index.md)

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
