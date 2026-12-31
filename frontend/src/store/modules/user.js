import { defineStore } from 'pinia'
import { login as loginApi } from '@/api/login'
import {
  getToken,
  setToken,
  removeToken,
  getNickname,
  setNickname,
  removeNickname,
  getRole,
  setRole,
  removeRole
} from '@/utils/auth'

/**
 * 用户状态（若依里对应 store/modules/user.js）
 *
 * 登录态落盘到 localStorage，刷新页面不丢；按钮权限按角色映射判断。
 */

// 角色 → 权限点映射（admin 全放行，单独判断）
const ROLE_PERMISSIONS = {
  sales: ['erp:customer:add'],
  finance: ['fi:invoice:export'],
  planner: ['mes:workOrder:report']
}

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
      // 后端约定 HTTP 200 里用 code 表示业务结果，失败时不落盘登录态
      if (res.code !== 200) {
        throw new Error(res.msg || '登录失败')
      }
      const { token = '', nickname = '', role = '' } = res.data || {}
      this.token = token
      this.nickname = nickname || '访客'
      this.role = role
      setToken(this.token)
      setNickname(this.nickname)
      setRole(this.role)
      return res
    },
    async logout() {
      this.token = ''
      this.nickname = '访客'
      this.role = ''
      removeToken()
      removeNickname()
      removeRole()
      // 动态 import 避免 store 与 router 在模块初始化阶段循环依赖
      const { default: router } = await import('@/router')
      await router.push('/login')
    },
    hasPermi(perm) {
      if (this.role === 'admin') return true
      // 兼容传单个权限字符串或权限数组（数组任意一项满足即可）
      const required = Array.isArray(perm) ? perm : [perm]
      const owned = ROLE_PERMISSIONS[this.role] || []
      return required.some((item) => owned.includes(item))
    }
  }
})
