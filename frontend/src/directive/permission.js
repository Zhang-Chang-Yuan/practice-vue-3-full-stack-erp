import { useUserStore } from '@/store/modules/user'

/**
 * 按钮权限指令：v-hasPermi="['erp:customer:add']"
 *
 * 在 mounted / updated 时读取当前用户权限：binding.value 支持权限字符串或数组，
 * 任意一项满足即保留元素，否则把元素从 DOM 中移除。
 * 注意：useUserStore() 必须在钩子函数内部调用（模块顶层执行时 pinia 还没安装）。
 */
function applyPermission(el, binding) {
  const userStore = useUserStore()
  const required = Array.isArray(binding.value) ? binding.value : [binding.value]
  if (!userStore.hasPermi(required)) {
    // parentNode 可能已被移除，用可选链兜底
    el.parentNode?.removeChild(el)
  }
}

export default {
  mounted(el, binding) {
    applyPermission(el, binding)
  },
  updated(el, binding) {
    applyPermission(el, binding)
  }
}
