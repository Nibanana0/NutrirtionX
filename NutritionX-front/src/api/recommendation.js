import request from '@/utils/request.js'

// 触发生成（基于健康信息）
export const generateRecommendations = (healthInfo) => {
  return request.post('/recommendations/generate', healthInfo)
}

// 查询最新（或指定日期）3推荐+3避免，返回详细信息
// 用户ID从后端登录上下文获取，无需前端传递
export const getLatestRecommendations = (date) => {
  const params = new URLSearchParams()
  if (date) params.append('date', date)
  const queryString = params.toString()
  return request.get(`/recommendations/latest${queryString ? '?' + queryString : ''}`)
}


