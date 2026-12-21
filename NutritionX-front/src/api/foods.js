import request from '@/utils/request.js'

export const listFoodsService = (params = {}) => {
  const {
    keyword = '',
    category = '',
    season = '',
    wuxing = '',
    pageNum = 1,
    pageSize = 12,
  } = params
  const query = new URLSearchParams()
  if (keyword) query.append('keyword', keyword)
  if (category) query.append('category', category)
  if (season) query.append('season', season)
  if (wuxing) query.append('wuxing', wuxing)
  query.append('pageNum', pageNum)
  query.append('pageSize', pageSize)
  return request.get(`/foods?${query.toString()}`)
}

export const getFoodDetailService = (id) => {
  return request.get(`/foods/${id}`)
}


