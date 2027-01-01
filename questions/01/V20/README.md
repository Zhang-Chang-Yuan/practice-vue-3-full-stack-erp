# V20 ECharts 组件封装

> 期：`01` ｜ 出题范围：`questions/L5-advanced.md` ｜ [返回题目索引](../../index.md)

**文件**：`src/components/BaseChart/index.vue`（TODO V20）

**业务背景**
工作台和经营分析一共 4 张图。如果每个页面都写一遍 `echarts.init` / `setOption` / `resize` / `dispose`，
四个页面就是四份重复代码，而且最容易出两个经典 bug：切页面报 "Initialize failed: invalid dom"、窗口缩放图不变形。

**需求**
把 `BaseChart` 做成一个「给 option 就出图」的组件：
1. 渲染真实容器（替换掉现在的 `el-empty`）。
2. `onMounted` 初始化实例并 `setOption(props.option)`。
3. `watch(() => props.option, ...)` 深度监听，option 变就重设（父组件的 computed 数据到了才画）。
4. 监听窗口 resize（或 `ResizeObserver` 监听容器）→ `chart.resize()`。
5. `onBeforeUnmount`：移除监听 + `chart.dispose()`。
6. 支持 `loading` prop：`chart.showLoading()/hideLoading()`（可选，但推荐）。

**提示**
- `echarts.init(dom)` 时 dom 必须有宽高；父容器高度由 `height` prop 控制，别写死 0。
- 一定要 `dispose()`，否则切页面次数多了内存里堆一堆实例。
- `setOption(opt, true)` 第二个参数 `notMerge=true`，避免上一次的 series 残留。
- 想更严谨可用 `ResizeObserver`，比 `window.resize` 更准（侧边栏折叠也能触发）。

**验收清单**
- [ ] 工作台「近 6 个月销售趋势」出折线图（做完 V21 才有数据）
- [ ] 经营分析「客户销售额 TOP 5」横向柱状图、「物料分类占比」饼图正常
- [ ] 拖动浏览器窗口宽度，图表跟着变（不是被裁切）
- [ ] 在三个页面之间来回切 10 次，控制台无报错、无内存告警
- [ ] 折叠/展开侧边栏后图表不挤压变形（加分项）

**自查锚点**：全站共 4 个图表实例（工作台 2 + 经营分析 2）；切页面后 `echarts.getInstanceByDom` 不应残留旧实例。
