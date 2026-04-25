import request from '@/utils/request'

export const getFollowings = (userId, params) => {
  return request.get(`/users/${userId}/followings`, { params })
}

export const getFollowers = (userId, params) => {
  return request.get(`/users/${userId}/followers`, { params })
}

export const toggleFollow = (followingId) => {
  return request.post(`/users/${followingId}/follow`)
}

export const getUserStats = (userId) => {
  return request.get(`/users/${userId}/stats`)
}
