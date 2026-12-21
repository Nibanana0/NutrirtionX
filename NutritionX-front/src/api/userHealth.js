import request from '@/utils/request'

/**
 * 创建健康信息接口
 * @param {Object} healthInfo - 健康信息对象
 * @returns {Promise}
 */
export const createHealthInfoService = (healthInfo) => {
  // 健康信息字段验证
  const {
    gender,
    age,
    height,
    weight,
    symptoms,
    chronicDiseases,
    medications,
    allergies,
    foodRestrictions,
    tastePreferences
  } = healthInfo || {}

  // 必填字段验证
  if (!gender) {
    return Promise.reject({
      code: 1,
      message: '性别为必填项'
    })
  }

  if (!age || age < 1 || age > 120) {
    return Promise.reject({
      code: 1,
      message: '年龄必须在1-120岁之间'
    })
  }

  if (!height || height < 50 || height > 250) {
    return Promise.reject({
      code: 1,
      message: '身高必须在50-250cm之间'
    })
  }

  if (!weight || weight < 20 || weight > 300) {
    return Promise.reject({
      code: 1,
      message: '体重必须在20-300kg之间'
    })
  }

  // 构建健康信息对象
  const healthData = {
    gender,
    age: parseInt(age),
    height: parseFloat(height),
    weight: parseFloat(weight),
    symptoms: symptoms || '',
    chronicDiseases: chronicDiseases || '',
    medications: medications || '',
    allergies: allergies || '',
    foodRestrictions: foodRestrictions || '',
    tastePreferences: Array.isArray(tastePreferences) ? tastePreferences.join(',') : (tastePreferences || '')
  }

  // 调用后端创建健康信息接口
  return request.post('/user-health/health-info', healthData)
}

// 新增：按用户ID获取健康信息
export const getHealthInfoByUserId = (userId) => {
  return request.get(`/user-health/byUser?userId=${encodeURIComponent(userId)}`)
}

// 新增：获取当前登录用户的健康信息（后端从token解析userId）
export const getMyHealthInfo = () => {
  return request.get('/user-health/getHealth')
}