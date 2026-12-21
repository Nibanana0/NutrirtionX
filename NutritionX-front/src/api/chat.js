import request from '../utils/request.js'

/**
 * AI咨询模块API接口
 * 与后端ChatController交互，支持流式响应
 */

// 错误类型常量
const ERROR_TYPES = {
  NETWORK_ERROR: 'NETWORK_ERROR',
  SERVER_ERROR: 'SERVER_ERROR',
  TIMEOUT_ERROR: 'TIMEOUT_ERROR',
  VALIDATION_ERROR: 'VALIDATION_ERROR'
}

// 服务状态检查
let serviceStatus = {
  lastCheck: 0,
  isAvailable: true,
  retryCount: 0
}

/**
 * 发送AI咨询请求（增强版），支持真正的流式响应处理
 * @param {string} memoryId - 会话记忆ID
 * @param {string} question - 用户问题
 * @param {Object} options - 配置选项
 * @param {Function} onMessage - 流式消息回调函数
 * @returns {Promise} 返回最终响应结果
 */
export const chatService = async (memoryId, question, options = {}, onMessage) => {
  const {
    timeout = 30000, // 30秒超时
    maxRetries = 3,  // 最大重试次数
    retryDelay = 1000, // 重试延迟
    // 新增：逐字/小片段滴灌参数
    charDelayMs = 35, // 每次滴灌的时间间隔（毫秒）
    charsPerTick = 2  // 每次滴灌输出的字符数
  } = options

  // 参数验证
  if (!memoryId || memoryId.trim() === '') {
    return Promise.reject({
      code: 1,
      type: ERROR_TYPES.VALIDATION_ERROR,
      message: '会话记忆ID不能为空'
    })
  }

  if (!question || question.trim() === '') {
    return Promise.reject({
      code: 1,
      type: ERROR_TYPES.VALIDATION_ERROR,
      message: '问题内容不能为空'
    })
  }

  // 检查服务状态
  if (!serviceStatus.isAvailable && Date.now() - serviceStatus.lastCheck < 60000) {
    return Promise.reject({
      code: 503,
      type: ERROR_TYPES.SERVER_ERROR,
      message: 'AI服务暂时不可用，请稍后再试'
    })
  }

  // 使用 EventSource 处理标准 SSE 流
  const executeRequest = async (attempt = 1) => {
    return new Promise(async (resolve, reject) => {
      try {
        const url = `/api/chat?memoryId=${encodeURIComponent(memoryId)}&question=${encodeURIComponent(question)}`
        const es = new EventSource(url)

        let hasMessage = false
        let accumulatedText = ''
        // 用于前端细粒度滴灌渲染的缓冲和定时器
        let emissionBuffer = ''
        let emissionTimer = null
        let finished = false
        const timer = setTimeout(() => {
          if (!finished) {
            es.close()
            // 超时也返回已累计内容，避免触发降级
            resolve({ success: true, data: accumulatedText })
          }
        }, timeout)

        es.onmessage = (e) => {
          hasMessage = true
          const chunk = e.data || ''
          // 累计文本（返回值使用）
          accumulatedText += chunk
          // 累计到滴灌缓冲
          emissionBuffer += chunk
          // 启动滴灌
          if (onMessage && !emissionTimer) {
            emissionTimer = setInterval(() => {
              if (emissionBuffer.length > 0) {
                const slice = emissionBuffer.slice(0, Math.max(1, charsPerTick))
                emissionBuffer = emissionBuffer.slice(Math.max(1, charsPerTick))
                onMessage({ content: slice })
              } else if (finished) {
                clearInterval(emissionTimer)
                emissionTimer = null
              }
            }, Math.max(10, charDelayMs))
          }
        }

        es.onerror = async () => {
          clearTimeout(timer)
          es.close()
          finished = true

          // 如果没有任何消息且允许重试
          if (!hasMessage && attempt < maxRetries) {
            await new Promise(r => setTimeout(r, retryDelay * attempt))
            try {
              const retryResult = await executeRequest(attempt + 1)
              resolve(retryResult)
            } catch (err) {
              reject(err)
            }
            return
          }

          // 认为流结束，尝试快速冲掉剩余缓冲
          if (onMessage && emissionBuffer.length > 0) {
            const rest = emissionBuffer
            emissionBuffer = ''
            onMessage({ content: rest })
          }

          // 认为流结束
          serviceStatus.isAvailable = true
          serviceStatus.retryCount = 0
          // 返回累计的内容，避免前端降级提示
          resolve({ success: true, data: accumulatedText })
        }
      } catch (error) {
        const errorInfo = classifyError(error)
        if (errorInfo.type === ERROR_TYPES.NETWORK_ERROR && attempt < maxRetries) {
          await new Promise(r => setTimeout(r, retryDelay * attempt))
          try {
            const retryResult = await executeRequest(attempt + 1)
            resolve(retryResult)
          } catch (err) {
            reject(err)
          }
          return
        }
        if (errorInfo.type === ERROR_TYPES.SERVER_ERROR) {
          serviceStatus.isAvailable = false
          serviceStatus.lastCheck = Date.now()
          serviceStatus.retryCount++
        }
        reject(errorInfo)
      }
    })
  }

  return executeRequest()
}

/**
 * 错误分类函数
 * @param {Error} error - 原始错误对象
 * @returns {Object} 分类后的错误信息
 */
const classifyError = (error) => {
  // 网络连接错误
  if (error.code === 'ECONNABORTED' || error.message?.includes('timeout')) {
    return {
      ...error,
      type: ERROR_TYPES.TIMEOUT_ERROR,
      message: '请求超时，请检查网络连接'
    }
  }
  
  // 网络错误
  if (error.message?.includes('Network Error') || error.message?.includes('ERR_NETWORK')) {
    return {
      ...error,
      type: ERROR_TYPES.NETWORK_ERROR,
      message: '网络连接失败，请检查网络设置'
    }
  }
  
  // 服务器错误
  if (error.response?.status >= 500) {
    return {
      ...error,
      type: ERROR_TYPES.SERVER_ERROR,
      message: '服务器内部错误，请稍后再试'
    }
  }
  
  // Redis连接错误（根据后端错误日志）
  if (error.response?.data?.includes('Redis') || error.message?.includes('Redis')) {
    return {
      ...error,
      type: ERROR_TYPES.SERVER_ERROR,
      message: 'AI服务暂时不可用（存储服务异常）'
    }
  }
  
  return {
    ...error,
    type: ERROR_TYPES.SERVER_ERROR,
    message: error.message || '未知错误'
  }
}

/**
 * 获取降级响应（当AI服务不可用时）
 * @param {string} question - 用户问题
 * @returns {Promise} 降级响应
 */
export const getFallbackResponse = async (question) => {
  const fallbackResponses = [
    '抱歉，AI服务暂时不可用。您的问题已记录，服务恢复后将优先处理。',
    '系统维护中，请稍后再试。',
    '当前服务繁忙，建议您稍后重试。'
  ]
  
  // 模拟延迟
  await new Promise(resolve => setTimeout(resolve, 1000))
  
  return {
    data: fallbackResponses[Math.floor(Math.random() * fallbackResponses.length)],
    isFallback: true
  }
}

/**
 * 检查AI服务状态
 * @returns {Promise<boolean>} 服务是否可用
 */
export const checkServiceStatus = async () => {
  try {
    const response = await request({
      url: '/health',
      method: 'get',
      timeout: 5000
    })
    
    serviceStatus.isAvailable = true
    serviceStatus.lastCheck = Date.now()
    return true
  } catch (error) {
    serviceStatus.isAvailable = false
    serviceStatus.lastCheck = Date.now()
    return false
  }
}

/**
 * 生成唯一的会话记忆ID
 * @returns {string} 唯一的会话记忆ID
 */
export const generateMemoryId = () => {
  return 'memory_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)
}

/**
 * 保存会话记录到本地存储
 * @param {string} memoryId - 会话记忆ID
 * @param {Object} conversation - 会话记录对象
 */
export const saveConversation = (memoryId, conversation) => {
  try {
    const conversations = getConversations()
    conversations[memoryId] = {
      id: memoryId,
      conversation: conversation,
      lastUpdated: new Date().toISOString()
    }
    localStorage.setItem('chat_conversations', JSON.stringify(conversations))
  } catch (error) {
    console.error('保存会话记录失败:', error)
  }
}

/**
 * 从本地存储获取会话记录
 * @param {string} memoryId - 会话记忆ID
 * @returns {Object|null} 会话记录对象
 */
export const getConversation = (memoryId) => {
  try {
    const conversations = getConversations()
    return conversations[memoryId] || null
  } catch (error) {
    console.error('获取会话记录失败:', error)
    return null
  }
}

/**
 * 获取所有会话记录
 * @returns {Object} 所有会话记录
 */
export const getConversations = () => {
  try {
    const stored = localStorage.getItem('chat_conversations')
    return stored ? JSON.parse(stored) : {}
  } catch (error) {
    console.error('获取会话记录失败:', error)
    return {}
  }
}

/**
 * 删除指定的会话记录
 * @param {string} memoryId - 会话记忆ID
 */
export const deleteConversation = (memoryId) => {
  try {
    const conversations = getConversations()
    delete conversations[memoryId]
    localStorage.setItem('chat_conversations', JSON.stringify(conversations))
  } catch (error) {
    console.error('删除会话记录失败:', error)
  }
}

/**
 * 清空所有会话记录
 */
export const clearAllConversations = () => {
  try {
    localStorage.removeItem('chat_conversations')
  } catch (error) {
    console.error('清空会话记录失败:', error)
  }
}

// 后端持久化接口
export const apiListConversations = async () => {
  return await request({ url: '/conversations', method: 'get' })
}

export const apiSaveConversation = async ({ memoryId, title, messagesJson }) => {
  return await request({ url: '/conversations', method: 'post', data: { memoryId, title, messagesJson } })
}

export const apiDeleteConversation = async (id) => {
  return await request({ url: `/conversations/${id}` , method: 'delete' })
}

export const apiClearConversations = async () => {
  return await request({ url: '/conversations', method: 'delete' })
}