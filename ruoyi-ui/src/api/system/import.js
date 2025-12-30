import request from '@/utils/request'

// 获取导入配置
export function getImportConfig(dataType) {
  return request({
    url: '/system/import/config',
    method: 'get',
    params: { dataType }
  })
}

// 导入资金数据
export function importFundData(data) {
  return request({
    url: '/system/import/fund',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data
  })
}

// 导入人员数据
export function importPersonData(data) {
  return request({
    url: '/system/import/person',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data
  })
}

// 导入文档数据
export function importDocumentData(data) {
  return request({
    url: '/system/import/document',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data
  })
}

// 导入证据数据
export function importEvidenceData(data) {
  return request({
    url: '/system/import/evidence',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data
  })
}
// 确保使用命名导出
export function importData(data) {
  return request({
    url: '/system/import',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data
  })
}
export function importDataAsync(data) {
  return request({
    url: '/fund/flow/importasync',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data
  })
}
export function getImportProgress(sessionId) {
  return request({
    url: '/fund/flow/progress',
    method: 'get',
    params: { sessionId } // 使用params传递参数
  })
}
/**
 * 人员档案专用导入API - 修复版
 */
export function importPersonArchive(formData) {
  return request({
    url: '/system/person/importData',
    method: 'post',
    data: formData, // 关键修复：使用data而不是formData
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 300000
  })
}

/**
 * 人员档案导入进度查询
 */
export function getPersonImportProgress(sessionId) {
  return request({
    url: '/system/person/personprogress',
    method: 'get',
    params: { sessionId }
  })
}
