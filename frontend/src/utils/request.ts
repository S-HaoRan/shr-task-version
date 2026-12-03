import axios, {
  type AxiosInstance,
  type AxiosResponse,
  type InternalAxiosRequestConfig
} from 'axios'
import { ElMessage } from 'element-plus'
import type { Result } from '@/types'
import { getToken, removeToken } from '@/utils/auth'

// 统一 axios 实例：baseURL 走 /api（dev 由 vite 代理，prod 由 nginx 反代）
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000
})

// 请求拦截：自动携带 token（放在 Authorization 头，无需 Bearer 前缀，与后端 Sa-Token 约定一致）
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = token
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截：统一解包 Result，集中处理 401/403 与业务错误
service.interceptors.response.use(
  (response: AxiosResponse<Result<unknown>>) => {
    const res = response.data
    if (res.code === 200) {
      return res.data as any
    }
    // 业务错误：弹出提示并 reject，交由调用方决定是否额外处理
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || 'Error'))
  },
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      // 未登录/登录过期：清理本地 token 并跳转登录页
      ElMessage.error('登录已过期，请重新登录')
      removeToken()
      const redirect = encodeURIComponent(window.location.hash.replace(/^#/, '') || '/')
      window.location.href = `#/login?redirect=${redirect}`
    } else if (status === 403) {
      ElMessage.error('没有权限执行该操作')
    } else {
      ElMessage.error(error.response?.data?.message || error.message || '网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default service
