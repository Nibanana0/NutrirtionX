import request from '@/utils/request.js'

/**
 * 上传文件到后端通用上传接口
 * 后端接口：POST /upload，表单字段名：file
 * 返回：Result<String>，data 为可访问的文件 URL
 * @param {File} file
 * @returns {Promise}
 */
export const uploadFileService = (file) => {
  if (!file) {
    return Promise.reject({ code: 1, message: '未选择文件' })
  }

  const formData = new FormData()
  formData.append('file', file)

  return request.post('/upload', formData)
}


