# V12 客户 API 模块

> 期：`01` ｜ 出题范围：`questions/L3-intermediate.md` ｜ [返回题目索引](../../index.md)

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
