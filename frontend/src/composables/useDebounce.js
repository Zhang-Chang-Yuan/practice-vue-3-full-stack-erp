import { onUnmounted } from 'vue'

/**
 * 防抖（搜索框输入时避免每敲一个字就打一次接口）
 *
 * 返回一个函数：重复调用时先 clearTimeout 清掉上一次定时器，再重新计时，
 * delay 毫秒内没有新调用才真正执行 fn(...args)。
 * 额外暴露：
 *   - cancel()：取消等待中的调用（例如回车立即查询前先取消待执行的防抖）
 *   - flush()：立即执行等待中的调用
 * 组件卸载时（onUnmounted）自动清掉定时器，避免卸载后仍触发回调。
 *
 * @param {Function} fn 需要防抖的函数
 * @param {number} delay 延迟毫秒数，默认 300
 */
export function useDebounce(fn, delay = 300) {
  let timer = null
  let lastArgs = null
  let lastThis = null

  function clearTimer() {
    if (timer !== null) {
      clearTimeout(timer)
      timer = null
    }
  }

  function debounced(...args) {
    lastArgs = args
    lastThis = this
    clearTimer()
    timer = setTimeout(() => {
      timer = null
      const ctx = lastThis
      const callArgs = lastArgs
      lastArgs = null
      lastThis = null
      fn.apply(ctx, callArgs)
    }, delay)
  }

  debounced.cancel = () => {
    clearTimer()
    lastArgs = null
    lastThis = null
  }

  debounced.flush = () => {
    if (timer === null) return
    clearTimer()
    const ctx = lastThis
    const callArgs = lastArgs
    lastArgs = null
    lastThis = null
    fn.apply(ctx, callArgs)
  }

  onUnmounted(() => {
    clearTimer()
  })

  return debounced
}
