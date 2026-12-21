import request from '@/utils/request.js'

/**
 * 添加收藏接口
 * @param {Number} foodId - 食材ID
 * @returns {Promise}
 */
export const addFavoriteService = (foodId) => {
  if (!foodId || Number.isNaN(foodId)) {
    return Promise.reject({ 
      code: 1, 
      message: '食材ID不合法' 
    })
  }
  return request.post(`/favorites/${foodId}`)
}

/**
 * 取消收藏接口
 * @param {Number} foodId - 食材ID
 * @returns {Promise}
 */
export const removeFavoriteService = (foodId) => {
  if (!foodId || Number.isNaN(foodId)) {
    return Promise.reject({ 
      code: 1, 
      message: '食材ID不合法' 
    })
  }
  return request.delete(`/favorites/${foodId}`)
}

/**
 * 获取收藏列表接口
 * 不传递 userId，后端从 token 中获取当前登录用户的 ID
 * @returns {Promise}
 */
export const listFavoriteService = () => {
  return request.get(`/favorites`)
}



