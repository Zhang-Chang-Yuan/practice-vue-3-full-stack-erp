import { defineStore } from 'pinia'
import { login as loginApi } from '@/api/login'
import { getToken, setToken, removeToken, getNickname, setNickname, getRole, setRole } from '@/utils/auth'

/**
 * 用户状态（若依里对应 store/modules/user.js）
 *
 * TODO V18：把登录态管起来
 *   V18-1 login(form)：调用 loginApi(form)，成功后把 token/nickname/role 写进
 *          state 和 localStorage（setToken / setNickname / setRole）
 *   V18-2 logout()：清空 state 与 localStorage，并跳回 /login
 *   V18-3 hasPermi(perm)：角色权限判断，练习约定：
 *          admin 拥有全部权限；sales 有 'erp:customer:add'；
 *          finance 有 'fi:invoice:export'；planner 有 'mes:workOrder:report'
 *  验收见 exercises/L4-composition-state.md 第 18 题
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    nickname: getNickname() || '访客',
    role: getRole() || ''
  }),
  getters: {
    isLogin: (state) => !!state.token
  },
  actions: {
    async login(form) {
      const res = await loginApi(form)
      // TODO V18-1：登录成功后保存 token / nickname / role（state + localStorage）
      //   现在只把结果返回，没落盘，所以刷新页面就丢了
      return res
    },
    logout() {
      // TODO V18-2：清 token、清 state、清 localStorage，然后 router.push('/login')
      console.warn('TODO V18-2 logout 未实现')
    },
    hasPermi(perm) {
      // TODO V18-3：按角色返回 true/false（admin 全放行）
      return true
    }
  }
})
