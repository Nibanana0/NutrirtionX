import { defineStore } from 'pinia'
import { userLogoutService } from '@/api/user.js'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    isAuthenticated: false
  }),
  
  actions: {
    setUser(userData) {
      this.user = userData
      this.isAuthenticated = true
      // 将用户信息保存到 localStorage
      localStorage.setItem('user', JSON.stringify(userData))
    },
    
    updateUserInfo(updatedInfo) {
      if (this.user) {
        this.user = { ...this.user, ...updatedInfo }
        // 更新 localStorage
        localStorage.setItem('user', JSON.stringify(this.user))
      }
    },
    
    updateNickname(newNickname) {
      if (this.user) {
        this.user.username = newNickname
        // 更新 localStorage
        localStorage.setItem('user', JSON.stringify(this.user))
      }
    },
    
    updateAvatar(newAvatarUrl) {
      if (this.user) {
        this.user.avatar = newAvatarUrl
        localStorage.setItem('user', JSON.stringify(this.user))
      }
    },
    
    async logout() {
      try {
        // 调用后端退出登录接口
        await userLogoutService()
      } catch (error) {
        console.error('退出登录接口调用失败:', error)
        // 即使后端调用失败，也要清除前端状态
      } finally {
        this.user = null
        this.isAuthenticated = false
        // 清除 localStorage 中的用户信息和token
        localStorage.removeItem('user')
        localStorage.removeItem('token')
      }
    },
    
    // 从 localStorage 恢复用户信息
    restoreUser() {
      const savedUser = localStorage.getItem('user')
      if (savedUser) {
        this.user = JSON.parse(savedUser)
        this.isAuthenticated = true
      }
    }
  }
})