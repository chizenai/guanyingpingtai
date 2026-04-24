import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)
  const token = ref(localStorage.getItem('token') || '')
  
  const isLoggedIn = computed(() => !!token.value)
  
  const initUser = () => {
    const storedUser = localStorage.getItem('user')
    if (storedUser) {
      userInfo.value = JSON.parse(storedUser)
    }
  }
  
  const doLogin = async (loginData) => {
    const result = await login(loginData)
    userInfo.value = result
    token.value = result.token
    localStorage.setItem('token', result.token)
    localStorage.setItem('user', JSON.stringify(result))
    return result
  }
  
  const doRegister = async (registerData) => {
    const result = await register(registerData)
    userInfo.value = result
    token.value = result.token
    localStorage.setItem('token', result.token)
    localStorage.setItem('user', JSON.stringify(result))
    return result
  }
  
  const logout = () => {
    userInfo.value = null
    token.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }
  
  return {
    userInfo,
    token,
    isLoggedIn,
    initUser,
    doLogin,
    doRegister,
    logout
  }
})
