import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useTokenStore = defineStore('token', () => {
  const token = ref('')
  const username = ref('')

  const setToken = (tokenData) => {
    token.value = tokenData.token || ''
    username.value = tokenData.username || ''
    // 同时存储到localStorage
    localStorage.setItem('token', token.value)
    localStorage.setItem('username', username.value)
  }

  const clearToken = () => {
    token.value = ''
    username.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('username')
  }

  const getToken = () => {
    return token.value || localStorage.getItem('token') || ''
  }

  const getUsername = () => {
    return username.value || localStorage.getItem('username') || ''
  }

  const isLoggedIn = () => {
    return !!getToken()
  }

  // 初始化时从localStorage加载
  const initFromStorage = () => {
    token.value = localStorage.getItem('token') || ''
    username.value = localStorage.getItem('username') || ''
  }

  // 立即初始化
  initFromStorage()

  return {
    token,
    username,
    setToken,
    clearToken,
    getToken,
    getUsername,
    isLoggedIn
  }
})