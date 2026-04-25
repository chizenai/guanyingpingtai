import request from '@/utils/request'

export const getComments = (videoId, params) => {
  return request.get(`/comments/video/${videoId}`, { params })
}

export const getReplies = (commentId, params) => {
  return request.get(`/comments/${commentId}/replies`, { params })
}

export const createComment = (data) => {
  return request.post('/comments', data)
}

export const toggleCommentLike = (commentId) => {
  return request.post(`/comments/${commentId}/like`)
}
