import request from '@/utils/request'

export const login = (data) => {
  return request.post('/auth/login', data)
}

export const register = (data) => {
  return request.post('/auth/register', data)
}

export const refreshToken = (refreshToken) => {
  return request.post('/auth/refresh-token', { refreshToken })
}

export const logout = () => {
  return request.post('/auth/logout')
}

export const getCurrentUser = () => {
  return request.get('/auth/me')
}

export const getPasswordRequirements = () => {
  return request.get('/auth/password-requirements')
}
