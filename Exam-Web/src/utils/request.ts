import axios, { type AxiosInstance, type InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import type { ApiResult } from '@/types/api'
import { clearAuthStorage, getStoredToken } from '@/utils/storage'

const baseURL = import.meta.env.VITE_API_BASE ?? ''

function isPublicAuthPath(url?: string) {
  if (!url) return false
  return url.includes('/api/auth/login') || url.includes('/api/auth/register')
}

export const request: AxiosInstance = axios.create({
  baseURL,
  timeout: 120000,
  headers: { 'Content-Type': 'application/json' },
})

request.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  if (config.data instanceof FormData) {
    delete config.headers['Content-Type']
  }
  const token = getStoredToken()
  if (token && !isPublicAuthPath(config.url)) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

function handle401() {
  clearAuthStorage()
  const path = window.location.pathname + window.location.search
  if (!path.startsWith('/login') && !path.startsWith('/register')) {
    window.location.assign(`/login?redirect=${encodeURIComponent(path)}`)
  }
}

function notifyBusinessError(payload: ApiResult) {
  const msg = payload.message || '请求失败'
  if (payload.code === 403) {
    ElMessage.error(msg || '无权限')
    return
  }
  if (payload.code === 401) {
    if (msg.includes('账号已禁用')) {
      ElMessage.warning(msg)
    } else {
      ElMessage.error(msg)
    }
    handle401()
    return
  }
  ElMessage.error(msg)
}

request.interceptors.response.use(
  (res) => {
    const payload = res.data as ApiResult
    if (payload == null || typeof payload.code !== 'number') {
      return res.data
    }
    if (payload.code === 0) {
      return payload.data
    }
    notifyBusinessError(payload)
    return Promise.reject(new Error(payload.message || '业务错误'))
  },
  (err) => {
    const data = err.response?.data as ApiResult | undefined
    if (data && typeof data.code === 'number') {
      if (data.code === 403) {
        ElMessage.error(data.message || '无权限')
        return Promise.reject(err)
      }
      if (data.code === 401) {
        const msg = data.message || '未登录'
        if (msg.includes('账号已禁用')) {
          ElMessage.warning(msg)
        } else {
          ElMessage.error(msg)
        }
        handle401()
        return Promise.reject(err)
      }
    }
    const msg = data?.message || err.message || '网络错误'
    ElMessage.error(typeof msg === 'string' ? msg : '网络错误')
    return Promise.reject(err)
  }
)

export const uploadRequest: AxiosInstance = axios.create({
  baseURL,
  timeout: 600000,
})

uploadRequest.interceptors.request.use((config) => {
  const token = getStoredToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})
