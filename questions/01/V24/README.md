# V24 页面缓存与性能

> 期：`01` ｜ 出题范围：`questions/L5-advanced.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/layout/index.vue`（TODO V24）

**业务背景**
客户列表翻到第 2 页，去工单看一眼再回来——页码、滚动位置、查询条件全丢了。
但反过来，如果粗暴地把所有页面都缓存，改了数据回来看见的还是旧数据，业务员会更抓狂。

**需求**
1. 用 `<router-view v-slot="{ Component }">` + `<keep-alive :include="cachedViews">` 包住页面。
2. `cachedViews` 从路由表里筛：`meta.keepAlive === true` 的路由 `name` 集合（客户、订单、工单三个列表页打开 `keepAlive`）。
3. 被缓存页面里用 `onActivated` 决定刷新策略：例如客户列表只在「从详情页返回」时刷新，从别的菜单进来不刷新。
4. 在 README 里写清你的刷新策略和理由。

**提示**
- `keep-alive` 的 `include` 匹配的是**组件 name**，而路由的 `name` 和组件 name 不一定相同。
  `<script setup>` 里没有显式 name，可以 `defineOptions({ name: 'Customer' })`（Vue 3.3+）让两者对齐。
- `onActivated` 在首次挂载后也会触发一次，注意别让首屏请求发两遍。
- 别忘了 `detail` 页不要进缓存（每次都是不同的 id）。

**验收清单**
- [ ] 客户列表翻到第 2 页 → 切到工单 → 切回客户，仍在第 2 页
- [ ] 新增一个客户后返回列表，能看到新数据（说明刷新策略生效）
- [ ] 订单详情页不会被缓存成上一张单
- [ ] 切换 10 次页面，Network 里客户列表不是每次都请求

**自查锚点**：缓存页面 3 个（Customer / SalesOrder / WorkOrder）；详情页、工作台不进缓存。
