import request from '@/utils/request.js'

// 前端参数校验正则(与后端保持一致)
const USERNAME_REG = /^[a-zA-Z0-9_-]{3,16}$/
const PASSWORD_REG = /^[a-zA-Z0-9_-]{6,16}$/

/**
 * 用户注册接口
 * @param {Object} userData - 包含 username 和 password
 * @returns {Promise}
 */
export const userRegisterService = (userData) => {
  const { username, password } = userData || {}

  // 前端参数校验
  if (!USERNAME_REG.test(username)) {
    return Promise.reject({ 
      code: 1, 
      message: '用户名格式不合法（3-16位字母、数字、下划线或连字符）' 
    })
  }
  if (!PASSWORD_REG.test(password)) {
    return Promise.reject({ 
      code: 1, 
      message: '密码格式不合法（6-16位字母、数字、下划线或连字符）' 
    })
  }

  // 后端接口未使用 @RequestBody,使用表单提交
  const form = new URLSearchParams()
  form.append('username', username)
  form.append('password', password)

  // 调用后端 /register 接口
  return request.post('/user/register', form)
}

/**
 * 用户登录接口
 * @param {Object} userData - 包含 username 和 password
 * @returns {Promise}
 */
export const userLoginService = (userData) => {
  const { username, password } = userData || {}

  // 前端参数校验
  if (!USERNAME_REG.test(username)) {
    return Promise.reject({ 
      code: 1, 
      message: '用户名格式不合法（3-16位字母、数字、下划线或连字符）' 
    })
  }
  if (!PASSWORD_REG.test(password)) {
    return Promise.reject({ 
      code: 1, 
      message: '密码格式不合法（6-16位字母、数字、下划线或连字符）' 
    })
  }

  // 后端接口未使用 @RequestBody,使用表单提交
  const form = new URLSearchParams()
  form.append('username', username)
  form.append('password', password)

  // 调用后端 /login 接口
  return request.post('/user/login', form)
}

/**
 * 修改用户昵称接口
 * @param {Object} userData - 包含 userId 和 newNickname
 * @returns {Promise}
 */
export const updateUserNicknameService = (userData) => {
  const { userId, newNickname } = userData || {}

  // 前端参数校验
  if (!userId) {
    return Promise.reject({ 
      code: 1, 
      message: '用户ID不能为空' 
    })
  }
  
  if (!newNickname || newNickname.trim().length === 0) {
    return Promise.reject({ 
      code: 1, 
      message: '昵称不能为空' 
    })
  }
  
  if (newNickname.trim().length < 2 || newNickname.trim().length > 20) {
    return Promise.reject({ 
      code: 1, 
      message: '昵称长度应在2-20个字符之间' 
    })
  }

  // 后端接口使用表单提交
  const form = new URLSearchParams()
  form.append('userId', userId)
  form.append('username', newNickname.trim())

  // 调用后端 /updateNickname 接口
  return request.post('/user/updateName', form)
}

/**
 * 获取用户信息接口
 * @param {String} userId - 用户ID
 * @returns {Promise}
 */
export const getUserInfoService = (userId) => {
  if (!userId) {
    return Promise.reject({ 
      code: 1, 
      message: '用户ID不能为空' 
    })
  }

  // 调用后端 /getUserInfo 接口
  return request.get(`/user/getUserInfo?userId=${userId}`)
}

/**
 * 修改用户密码接口
 * @param {Object} passwordData - 包含 userId, oldPassword, newPassword
 * @returns {Promise}
 */
export const updateUserPasswordService = (passwordData) => {
  const { userId, oldPassword, newPassword } = passwordData || {}

  // 前端参数校验
  if (!userId) {
    return Promise.reject({ 
      code: 1, 
      message: '用户ID不能为空' 
    })
  }
  
  if (!oldPassword || oldPassword.trim().length === 0) {
    return Promise.reject({ 
      code: 1, 
      message: '原密码不能为空' 
    })
  }
  
  if (!newPassword || newPassword.trim().length === 0) {
    return Promise.reject({ 
      code: 1, 
      message: '新密码不能为空' 
    })
  }
  
  if (!PASSWORD_REG.test(newPassword)) {
    return Promise.reject({ 
      code: 1, 
      message: '新密码格式不合法（6-16位字母、数字、下划线或连字符）' 
    })
  }
  
  if (oldPassword === newPassword) {
    return Promise.reject({ 
      code: 1, 
      message: '新密码不能与原密码相同' 
    })
  }

  // 后端接口使用表单提交
  const form = new URLSearchParams()
  form.append('userId', userId)
  form.append('oldPassword', oldPassword)
  form.append('newPassword', newPassword)

  // 调用后端 /updatePassword 接口
  return request.post('/user/updatePassword', form)
}

/**
 * 用户退出登录接口
 * @returns {Promise}
 */
export const userLogoutService = () => {
  // 调用后端 /logout 接口
  return request.post('/user/logout')
}

/**
 * 用户上传头像（并持久化到用户表）
 * @param {File} file
 * @returns {Promise}
 */
export const uploadUserAvatarService = (file) => {
  if (!file) {
    return Promise.reject({ code: 1, message: '未选择文件' })
  }
  const formData = new FormData()
  formData.append('file', file)
  const token = localStorage.getItem('token') || ''
  return request.post('/user/uploadAvatar', formData, {
    headers: token ? { Authorization: `Bearer ${token}` } : {}
  })
}

/**
 * 获取当前登录用户头像URL
 * 后端需从token解析用户并返回头像URL字符串
 */
export const getUserAvatarService = () => {
  return request.get('/user/getAvatar')
}

