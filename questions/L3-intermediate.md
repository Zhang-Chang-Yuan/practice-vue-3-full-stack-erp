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

## 本期题目

- [V11 axios 封装与拦截器](01/V11/README.md)
- [V12 客户 API 模块](01/V12/README.md)
- [V13 路由守卫](01/V13/README.md)
- [V14 订单详情页](01/V14/README.md)
- [V15 查询参数与分页](01/V15/README.md)
