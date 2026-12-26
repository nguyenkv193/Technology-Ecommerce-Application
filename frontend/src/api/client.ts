import axios, { type AxiosResponse, type InternalAxiosRequestConfig } from 'axios'
import type { ApiResponse } from '@/types'

// Axios instance cho Backend Spring Boot
const apiClient = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json'
  }
})

export interface ApiError extends Error {
  status?: number
  isNetworkError?: boolean
}

type UnauthorizedHandler = () => void
let unauthorizedHandler: UnauthorizedHandler | null = null

export const setUnauthorizedHandler = (handler: UnauthorizedHandler | null) => {
  unauthorizedHandler = handler
}

// Request Interceptor: Tự động đính kèm Bearer Token nếu có
apiClient.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = localStorage.getItem('techstore_access_token')
  if (token && config.headers) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
}, (error) => {
  return Promise.reject(error)
})

// Response Interceptor: Xử lý hết hạn token hoặc mã lỗi chuẩn ApiResponse
apiClient.interceptors.response.use(
  (response: AxiosResponse<ApiResponse<any>>) => response.data as any,
  (error) => {
    const status = error.response?.status as number | undefined
    const isNetworkError = !error.response
    if (status === 401) {
      const requestUrl = String(error.config?.url || '')
      if (!requestUrl.includes('/auth/login') && !requestUrl.includes('/users/change-password')) {
        localStorage.removeItem('techstore_access_token')
        localStorage.removeItem('techstore_refresh_token')
        localStorage.removeItem('techstore_user')
        unauthorizedHandler?.()
      }
    }
    const message = error.response?.data?.message || (
      isNetworkError
        ? 'Không thể kết nối đến máy chủ, vui lòng kiểm tra mạng và thử lại.'
        : 'Có lỗi xảy ra, vui lòng thử lại sau.'
    )
    const apiError: ApiError = new Error(message)
    if (status !== undefined) {
      apiError.status = status
    }
    if (isNetworkError) {
      apiError.isNetworkError = true
    }
    return Promise.reject(apiError)
  }
)

export { apiClient }
