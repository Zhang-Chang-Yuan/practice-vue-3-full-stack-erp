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
    // TODO V11-1：从 auth.js 取 token，存在则写进请求头
    //   config.headers['Authorization'] = 'Bearer ' + token
    // 要求：没有 token 时不要塞空头，避免后端打印一堆空 Bearer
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
    // TODO V11-2：统一错误处理
    //   1) error.code === 'ECONNABORTED' 或 message 含 timeout → 提示「请求超时」
    //   2) error.response 不存在 → 提示「后端未启动或网络异常」
    //   3) error.response.status === 401 → removeToken() 并跳转 /login
    //   4) 其余 → 用后端返回的 msg（若有）或「请求失败」
    // 提示统一用 ElMessage.error(...)
    return Promise.reject(error)
  }
)

export default service
