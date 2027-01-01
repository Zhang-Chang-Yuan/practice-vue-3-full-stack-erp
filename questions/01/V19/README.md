# V19 防抖搜索

> 期：`01` ｜ 出题范围：`questions/L4-composition-state.md` ｜ [返回题目索引](../../index.md)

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
