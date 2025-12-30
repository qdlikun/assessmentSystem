import request from '@/utils/request'

// 执行数据治理
export function executeGovernance(data) {
  return request({
    url: '/governance/execute',
    method: 'post',
    data: data
  })
}