import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, removeToken } from './auth'

// 统一请求出口（若依里是 src/utils/request.js 的 service 实例）
const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API || '/api',
  timeout: 15000
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    // 有 token 才写 Authorization，避免没有登录时塞空 Bearer 头
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器
service.interceptors.response.use(
  (response) => {
    // 后端约定：分页接口 { code, msg, rows, total }；普通接口 { code, msg, data }
    // 这里直接返回 response.data，页面里就不用每次 .data.data
    return response.data
  },
  (error) => {
    // 统一错误处理：提示后仍把错误抛给调用方，页面才能知道请求失败
    const message = error?.message || ''
    const response = error?.response

    if (error?.code === 'ECONNABORTED' || message.includes('timeout')) {
      ElMessage.error('请求超时，请稍后重试')
    } else if (!response) {
      // 请求根本没到服务器：后端没起、断网、跨域被拦
      ElMessage.error('后端未启动或网络异常')
    } else if (response.status === 401) {
      // 用 hash 跳转避免整页刷新，同时避免 request.js 直接 import router 造成循环依赖
      removeToken()
      ElMessage.error('登录已过期，请重新登录')
      window.location.hash = '#/login'
    } else {
      ElMessage.error(response.data?.msg || '请求失败')
    }

    return Promise.reject(error)
  }
)

export default service
