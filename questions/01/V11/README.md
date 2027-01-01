# V11 axios 封装与拦截器

> 期：`01` ｜ 出题范围：`questions/L3-intermediate.md` ｜ [返回题目索引](../../index.md)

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
