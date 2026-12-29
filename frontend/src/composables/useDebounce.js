import { onUnmounted } from 'vue'

/**
 * 防抖（搜索框输入时避免每敲一个字就打一次接口）
 *
 * TODO V19：实现防抖
 *   1) 返回一个函数，重复调用时先清掉上一个定时器，只保留最后一次
 *   2) delay 默认 300ms，可配置
 *   3) 组件卸载时清理定时器（onUnmounted）
 * 现在返回的是「立即执行」，所以每敲一个字就请求一次 —— 打开 Network 面板能看见
 */
export function useDebounce(fn, delay = 300) {
  let timer = null

  function debounced(...args) {
    // TODO V19：清旧定时器 → 起新定时器 → delay 后执行 fn(...args)
    fn(...args)
  }

  onUnmounted(() => {
    if (timer) clearTimeout(timer)
  })

  return debounced
}
