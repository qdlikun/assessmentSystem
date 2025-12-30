import request from '@/utils/request'


// 根据案件ID获取嫌疑人列表
export function getSuspectsByCase(caseId) {
  return request({
    url: '/system/person/by-case',
    method: 'get',
    params: { caseId }
  })
}
// 获取人员详细信息
export function getPersonDetail(personId) {
  return request({
    url: `/system/person/detail/${personId}`,
    method: 'get'
  })
}
// 获取人员画像评级
export function getPersonRating(personId) {
  return request({
    url: `/person/rating/${personId}`,
    method: 'get'
  })
}
// 统一关联分析
export function unifiedRelationAnalysis(data) {
  return request({
    url: '/system/personrelation/peronrelation-analysis',
    method: 'post',
     data: {
      personIds: data // 确保是对象格式
    }
  })
}