import request from '@/utils/request.js'

// 舌象分析API
export const analyzeTongueService = (tongueData) => {
  return request({
    url: '/api/tongue-diagnosis/analyze',
    method: 'post',
    data: tongueData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 获取舌象标注数据API
export const getTongueAnnotationsService = (diagnosisId) => {
  return request({
    url: `/api/tongue-diagnosis/annotations/${diagnosisId}`,
    method: 'get'
  })
}

// 舌诊历史记录API
export const getTongueDiagnosisHistoryService = (userId) => {
  return request({
    url: `/api/tongue-diagnosis/history/${userId}`,
    method: 'get'
  })
}

// 保存舌诊结果API
export const saveTongueDiagnosisService = (result) => {
  return request({
    url: '/api/tongue-diagnosis/save',
    method: 'post',
    data: result
  })
}

// 舌诊知识库API
export const getTongueDiagnosisKnowledgeService = () => {
  return request({
    url: '/api/tongue-diagnosis/knowledge',
    method: 'get'
  })
}

// 获取舌诊报告详情API
export const getTongueDiagnosisReportService = (reportId) => {
  return request({
    url: `/api/tongue-diagnosis/report/${reportId}`,
    method: 'get'
  })
}

// 生成分享码API
export const generateShareCodeService = (diagnosisId) => {
  return request({
    url: `/api/tongue-diagnosis/share/${diagnosisId}`,
    method: 'post'
  })
}

// 获取分享结果API
export const getShareResultService = (shareCode) => {
  return request({
    url: `/api/tongue-diagnosis/share/${shareCode}`,
    method: 'get'
  })
}