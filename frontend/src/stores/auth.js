import { defineStore } from 'pinia'
import { ref, computed, shallowRef } from 'vue'
import { logout as logoutApi } from '@/api/auth'
import { getUserProfile } from '@/api/user'

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const user = shallowRef(null)
  const isLoggedIn = computed(() => !!user.value)

  // 初始化 - 从 localStorage 读取用户信息
  const init = () => {
    try {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        user.value = JSON.parse(userStr)
      }
    } catch (error) {
      console.error('读取用户信息失败:', error)
      localStorage.removeItem('user')
    }
  }

  // 设置用户信息
  const setUser = (userData) => {
    user.value = userData
    if (userData) {
      localStorage.setItem('user', JSON.stringify(userData))
    } else {
      localStorage.removeItem('user')
    }
  }

  // 获取并更新用户信息
  const fetchUserProfile = async () => {
    try {
      const userData = await getUserProfile()
      if (userData) {
        setUser(userData)
      }
      return userData
    } catch (error) {
      console.error('获取用户信息失败:', error)
      throw error
    }
  }

  // 退出登录
  const logout = async () => {
    try {
      // 调用后端退出接口（清除 cookie）
      await logoutApi()
    } catch (error) {
      console.error('退出登录请求失败:', error)
      // 即使请求失败也继续清除本地状态
    } finally {
      // 清除本地用户信息
      setUser(null)
      // 清除 cookie（由后端处理，前端只需清除本地状态）
    }
  }

  // 初始化
  init()

  return {
    user,
    isLoggedIn,
    setUser,
    fetchUserProfile,
    logout
  }
})
