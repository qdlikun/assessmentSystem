import request from '@/utils/request'

// 查询案件管理列表
export function listCase(query) {
  return request({
    url: '/system/case/list',
    method: 'get',
    params: query
  })
}

// 查询案件管理详细
export function getCase(caseId) {
  return request({
    url: '/system/case/' + caseId,
    method: 'get'
  })
}

// 新增案件管理
export function addCase(data) {
  return request({
    url: '/system/case',
    method: 'post',
    data: data
  })
}

// 修改案件管理
export function updateCase(data) {
  return request({
    url: '/system/case',
    method: 'put',
    data: data
  })
}

// 删除案件管理
export function delCase(caseId) {
  return request({
    url: '/system/case/' + caseId,
    method: 'delete'
  })
}

// 获取案件统计信息
export function getCaseStats() {
  return request({
    url: '/system/case/stats',
    method: 'get'
  })
}

// 获取最近案件列表
export function getRecentCases(limit) {
  return request({
    url: `/system/case/recent/${limit}`,
    method: 'get'
  })
}
