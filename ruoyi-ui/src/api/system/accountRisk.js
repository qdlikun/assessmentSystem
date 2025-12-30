import request from '@/utils/request'

/**
 * 获取账户风险评级列表
 * @param {Object} params 查询参数
 * @returns {Promise} 
 */
export function getAccountRiskRatings(params) {
  return request({
    url: '/system/accountRisk/ratings',
    method: 'get',
    params
  })
}

/**
 * 获取账户风险评级详情
 * @param {String} accountNumber 账户号码
 * @returns {Promise}
 */

export function getAccountRiskDetail(params) {
  return request({
    url: '/system/accountRisk/analyze',
    method: 'get',
    params: {
      accountNumber: params.accountNumber,
      caseId: params.caseId,
      startTime: params.startTime,
      endTime: params.endTime
    }
  })
}

/**
 * 更新风险阈值配置
 * @param {Object} data 阈值配置数据
 * @returns {Promise}
 */
export function updateRiskThreshold(data) {
  return request({
    url: '/system/accountRisk/threshold',
    method: 'put',
    data
  })
}