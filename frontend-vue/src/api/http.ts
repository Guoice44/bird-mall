import axios from 'axios'
import type { AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import { clearSession, getToken } from '../store/session'
import type { ApiResult } from '../types'

/**
 * 统一 HTTP 客户端。
 *
 * 约定：
 * 1. 所有请求统一挂在 `/api` 前缀下，由 Vite / Nginx 反向代理到后端，
 *    这样前端的页面路由（/cart、/orders、/product/1）不会和接口路径冲突；
 * 2. 请求自动带上 JWT；
 * 3. 响应统一解包 {@link ApiResult}，业务失败（code != 200）直接弹出提示并抛错；
 * 4. 401 时清理本地会话并跳转登录页。
 */
const http = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status as number | undefined
    const body = error.response?.data
    const message: string = body?.msg || body?.error || error.message || '网络异常，请稍后重试'
    if (status === 401) {
      clearSession()
      ElMessage.warning(message)
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    } else {
      ElMessage.error(message)
    }
    return Promise.reject(new Error(message))
  },
)

export async function request<T>(config: AxiosRequestConfig): Promise<T> {
  const response = await http.request<ApiResult<T>>(config)
  const body = response.data
  if (!body || typeof body.code !== 'number') {
    ElMessage.error('服务端响应格式异常')
    throw new Error('invalid response')
  }
  if (body.code !== 200) {
    ElMessage.error(body.msg || '操作失败')
    throw new Error(body.msg || '操作失败')
  }
  return body.data
}

/** 把普通对象转成表单参数（后端多数写接口使用 @RequestParam） */
export function toForm(data: Record<string, unknown>): URLSearchParams {
  const form = new URLSearchParams()
  Object.entries(data).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') {
      return
    }
    if (Array.isArray(value)) {
      value.forEach((item) => form.append(key, String(item)))
      return
    }
    form.append(key, String(value))
  })
  return form
}

export default http
