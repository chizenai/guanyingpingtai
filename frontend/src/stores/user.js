import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register, refreshToken, logout } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)
  const token = ref(localStorage.getItem('token') || '')
  const refreshTokenValue = ref(localStorage.getItem('refreshToken') || '')
  
  const isLoggedIn = computed(() => !!token.value)
  
  const initUser = () => {
    const storedUser = localStorage.getItem('user')
    if (storedUser) {
      userInfo.value = JSON.parse(storedUser)
    }
    const storedToken = localStorage.getItem('token')
    if (storedToken) {
      token.value = storedToken
    }
    const storedRefreshToken = localStorage.getItem('refreshToken')
    if (storedRefreshToken) {
      refreshTokenValue.value = storedRefreshToken
    }
  }
  
  const doLogin = async (loginData) => {
    const result = await login(loginData)
    userInfo.value = {
      id: result.id,
      username: result.username,
      nickname: result.nickname,
      avatar: result.avatar,
      email: result.email
    }
    token.value = result.token
    refreshTokenValue.value = result.refreshToken
    
    localStorage.setItem('token', result.token)
    localStorage.setItem('refreshToken', result.refreshToken)
    localStorage.setItem('user', JSON.stringify(userInfo.value))
    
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
  
  const doRefreshToken = async () => {
    if (!refreshTokenValue.value) {
      throw new Error('No refresh token available')
    }
    
    try {
      const result = await refreshToken(refreshTokenValue.value)
      token.value = result.token
      refreshTokenValue.value = result.refreshToken
      
      localStorage.setItem('token', result.token)
      localStorage.setItem('refreshToken', result.refreshToken)
      
      userInfo.value = {
        id: result.id,
        username: result.username,
        nickname: result.nickname,
        avatar: result.avatar,
        email: result.email
      }
      localStorage.setItem('user', JSON.stringify(userInfo.value))
      
      return result
    } catch (error) {
      doLogout()
      throw error
    }
  }
  
  const doLogout = async () => {
    try {
      await logout()
    } catch (e) {
      console.log('Logout API call failed, but proceeding with local logout')
    }
    
    userInfo.value = null
    token.value = ''
    refreshTokenValue.value = ''
    
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('user')
  }
  
  return {
    userInfo,
    token,
    refreshToken: refreshTokenValue,
    isLoggedIn,
    initUser,
    doLogin,
    doRegister,
    doRefreshToken,
    doLogout,
    logout: doLogout
  }
})
