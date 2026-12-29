import { useUserStore } from '@/store/modules/user'

/**
 * 按钮权限指令：v-hasPermi="['erp:customer:add']"
 *
 * TODO V23：实现权限控制
 *   1) 从 useUserStore() 拿 hasPermi
 *   2) binding.value 是权限数组，只要有一个不满足就 el.parentNode.removeChild(el)
 *   3) 注意：指令在 mounted 时执行，此时 pinia 已安装，可以在函数内部再调 useUserStore()
 * 现在什么都不做，所以按钮永远显示
 */
export default {
  mounted(el, binding) {
    const need = binding.value
    console.log('TODO V23 权限指令未实现', need)
  }
}
