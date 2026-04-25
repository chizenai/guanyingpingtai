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

export const getVideoActions = (videoId) => {
  return request.get(`/videos/${videoId}/actions`)
}

export const toggleLike = (videoId) => {
  return request.post(`/videos/${videoId}/like`)
}

export const giveCoin = (videoId, count = 1) => {
  return request.post(`/videos/${videoId}/coin?count=${count}`)
}

export const toggleFavorite = (videoId, folderId) => {
  const params = folderId ? { folderId } : {}
  return request.post(`/videos/${videoId}/favorite`, null, { params })
}

export const getVideoQualities = (videoId) => {
  return request.get(`/videos/${videoId}/qualities`)
}

export const getVideoProgress = (videoId) => {
  return request.get(`/videos/${videoId}/progress`)
}

export const saveVideoProgress = (videoId, progress, duration) => {
  const params = { progress }
  if (duration) {
    params.duration = duration
  }
  return request.post(`/videos/${videoId}/progress`, null, { params })
}

export const getDanmakus = (videoId, startTime, endTime) => {
  const params = {}
  if (startTime !== undefined) params.startTime = startTime
  if (endTime !== undefined) params.endTime = endTime
  return request.get(`/danmakus/video/${videoId}`, { params })
}

export const sendDanmaku = (data) => {
  return request.post('/danmakus', data)
}
