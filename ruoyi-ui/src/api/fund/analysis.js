import request from '@/utils/request'


export function getAccountTree(params) {
  return request({
    url: '/fund/analysis/accountTree',
    method: 'get',
    params: params
  })
}

// 数据拆分
export function splitData() {
  return request({
    url: '/fund/analysis/splitData',
    method: 'post'
  })
}

// 获取概览分析数据
export function getOverviewData(data) {
  return request({
    url: '/fund/analysis/overview',
    method: 'post',
    data: data
  })
}
// 获取流入统计
export function getInflowStatistics(data) {
  return request({
    url: '/system/fundInflowAnalysis/statistics',
    method: 'post',
    data: data
  })
}

// 获取流入前十名
export function getTopInflows(data) {
  return request({
    url: '/system/fundInflowAnalysis/topInflows',
    method: 'post',
    data: {
      ...data,
      limit: 10
    }
  })
}

// 获取月度趋势
export function getMonthlyTrend(data) {
  return request({
    url: '/system/fundInflowAnalysis/monthlyTrend',
    method: 'post',
    data: data
  })
}

// 获取金额分布
export function getAmountDistribution(data) {
  return request({
    url: '/system/fundInflowAnalysis/amountDistribution',
    method: 'post',
    data: data
  })
}

// 获取平台分布
export function getPlatformDistribution(data) {
  return request({
    url: '/system/fundInflowAnalysis/platformDistribution',
    method: 'post',
    data: data
  })
}

// 获取异常流入
export function getAnomalyInflows(data) {
  return request({
    url: '/system/fundInflowAnalysis/anomalyInflows',
    method: 'post',
    data: data
  })
}
// 资金流出分析API

/**
 * 获取资金流出分析数据
 */
export function getOutflowAnalysis(data) {
  return request({
    url: '/system/fundOutflowAnalysis/analysis',
    method: 'post',
    data: data
  })
}

/**
 * 导出资金流出数据
 */
export function exportOutflowData(data) {
  return request({
    url: '/system/fundOutflowAnalysis/export',
    method: 'post',
    data: data,
    responseType: 'blob'
  })
}

/**
 * 标记可疑交易
 */
export function markSuspiciousTransaction(data) {
  return request({
    url: '/system/fundOutflowAnalysis/markSuspicious',
    method: 'post',
    data: data
  })
}

/**
 * 获取风险等级统计
 */
export function getRiskLevelStatistics(data) {
  return request({
    url: '/system/fundOutflowAnalysis/riskStats',
    method: 'post',
    data: data
  })
}

/**
 * 获取交易时间分布
 */
export function getTransactionTimeDistribution(data) {
  return request({
    url: '/system/fundOutflowAnalysis/timeDistribution',
    method: 'post',
    data: data
  })
}

/**
 * 综合查询
 */
 export function getFundFlowQuery(data) {
  return request({
    url: '/fund/query/fullField',
    method: 'post',
    data: data
  })
}
/**
 * 获取字段选项
 * @param {Object} data 请求参数
 * @returns {Promise}
 */
export function getFieldOptions(data) {
  return request({
    url: '/fund/query/fieldOptions',
    method: 'post',
    data: data
  })
}

/**
 * 获取用户选项
 * @param {Number} caseId 案件ID
 * @returns {Promise}
 */
export function getUserOptions(caseId) {
  return request({
    url: '/fund/query/fieldOptions',
    method: 'post',
    data: {
      fieldType: 'user',
      caseId: caseId
    }
  })
}

/**
 * 获取账号选项
 * @param {Number} caseId 案件ID
 * @returns {Promise}
 */
export function getAccountOptions(caseId) {
  return request({
    url: '/fund/query/fieldOptions',
    method: 'post',
    data: {
      fieldType: 'account',
      caseId: caseId
    }
  })
}

/**
 * 获取平台选项
 * @param {Number} caseId 案件ID
 * @returns {Promise}
 */
export function getPlatformOptions(caseId) {
  return request({
    url: '/fund/query/fieldOptions',
    method: 'post',
    data: {
      fieldType: 'platform',
      caseId: caseId
    }
  })
}
// 生成风险报告
export function generateRiskReport(params) {
  return request({
    url: '/fund/risk-reports/generateRiskReport',
    method: 'post',
    params: { // 使用params而不是data
      accountNumber: params.accountNumber,
      caseId: params.caseId,
      startTime: params.startTime,
      endTime: params.endTime,
      format:params.format
    },
    timeout: 300000,
    // 不设置responseType，让axios自动判断
    transformResponse: [function (data) {
  try {
    const parsed = JSON.parse(data);
    // 如果是JSON，检查是否有htmlContent字段
    if (parsed && parsed.data && parsed.data.htmlContent) {
      return {
        ...parsed,
        data: {
          ...parsed.data,
          htmlContent: parsed.data.htmlContent.replace(/<body[^>]*>|<\/body>/gi, '')
        }
      };
    }
    return parsed;
  } catch (e) {
    // 直接返回HTML时移除body标签
    return data.replace(/<body[^>]*>|<\/body>/gi, '');
  }
}]
  })
}
