import request from '@/utils/request'

export const getAllCategories = () => {
  return request.get('/categories')
}

export const getCategoriesByType = (type) => {
  return request.get(`/categories/type/${type}`)
}
