# V04 侧边栏菜单

> 期：`01` ｜ 出题范围：`questions/L1-basics.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/layout/index.vue`（两处 TODO：V04-1、V04-2）

**业务背景**
菜单现在是纯文字 + 一个方块占位符「□」，产品说太丑。另外点进「订单详情」后左侧菜单没有任何项高亮，用户不知道自己在哪里。

**需求**
1. **V04-1 图标**：把 `□` 换成动态图标组件，图标名来自路由 `meta.icon`（`Odometer` / `User` / `Document` / `SetUp` / `Money` / `DataLine`）。
2. **V04-2 高亮**：`activeMenu` 计算属性——如果 `route.path` 是某个菜单路径的「子孙」（例如 `/erp/salesOrder/detail/1` 属于 `/erp/salesOrder`），要返回父菜单路径，否则返回 `route.path`。
3. 顺手让「订单详情」这类 `meta.hidden` 的路由不出现在菜单里（`menuList` 里已经有 filter，确认它生效即可）。

**提示**
- `<component :is="item.meta.icon" />`——`main.js` 里已经把 `@element-plus/icons-vue` 全量注册成全局组件，直接写名字就能用。
- `startsWith` + `sort`（按 path 长度倒序）是判断「最长前缀匹配」的常用办法。
- `el-menu` 的 `:default-active` 只认「完全相等的 index」，所以必须自己算。

**验收清单**
- [ ] 6 个菜单项都有图标，没有「□」
- [ ] 点「销售订单」→ 该菜单高亮
- [ ] 双击一行进详情页 → 左侧「销售订单」仍然高亮
- [ ] 地址栏直接输 `#/fi/arInvoice` → 「应收发票」高亮

**自查锚点**：菜单共 6 项（工作台/客户管理/销售订单/生产工单/应收发票/经营分析）；详情页 `#/erp/salesOrder/detail/1` 不应出现第 7 个菜单项。
