import request from '@/utils/request'

export const getBannerVideos = () => {
  return request.get('/videos/banners')
}

export const getHotVideos = () => {
  return request.get('/videos/hot')
}

export const getRecommendedVideos = () => {
  return request.get('/videos/recommended')
}

export const getVideosByCategory = (categoryId, params) => {
  return request.get(`/videos/category/${categoryId}`, { params })
}

export const getVideosByType = (videoType, params) => {
  return request.get(`/videos/type/${videoType}`, { params })
}

export const searchVideos = (keyword, params) => {
  return request.get('/videos/search', { params: { keyword, ...params } })
}

export const getVideoById = (id) => {
  return request.get(`/videos/${id}`)
}
