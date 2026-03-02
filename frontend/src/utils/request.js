import axios from 'axios'
import { useAuthStore } from '@/stores/auth'

// 从环境变量获取API基础URL
export const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

// 创建axios实例
const service = axios.create({
  baseURL, // 后端API地址
  timeout: 150000,
  withCredentials: true, // 允许携带cookie
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 在每次请求前，可以通过调用后端API来更新cookie有效期
    // 这里我们添加一个自定义header来指示后端更新cookie
    config.headers['X-Update-Token-Expiry'] = 'true'
    
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 检查stateCode为401的情况
    if (res.stateCode === 401) {
      console.error('未授权，清除登录状态')
      const authStore = useAuthStore()
      authStore.logout()
      return Promise.reject(new Error('未授权，请重新登录'))
    }
    
    // 如果后端返回特定的错误码，可以在这里处理
    if (res.code && res.code !== 200) {
      console.error('业务错误:', res.message)
      return Promise.reject(new Error(res.message || 'Error'))
    }
    
    return res
  },
  error => {
    console.error('响应错误:', error)
    
    if (error.response) {
      // 尝试提取后端返回的错误信息
      const data = error.response.data
      if (data) {
        const message = data.message || data.error || (typeof data === 'string' ? data : null)
        if (message) {
          error.message = message
        }
      }

      const status = error.response.status
      
      switch (status) {
        case 401:
          // 未授权，跳转到登录页
          console.error('未授权，请重新登录')
          const authStore = useAuthStore()
          authStore.logout()
          // 可以在这里调用路由跳转到登录页
          window.location.href = '/login'
          break
        case 403:
          console.error('没有权限访问')
          break
        case 404:
          console.error('请求的资源不存在')
          break
        case 500:
          console.error('服务器错误')
          break
        default:
          console.error('未知错误')
      }
    }
    
    return Promise.reject(error)
  }
)

export default service