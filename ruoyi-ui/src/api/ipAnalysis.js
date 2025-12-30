import request from '@/utils/request'

// 获取IP分析概览数据
export function getIpOverview(params) {
  return request({
    url: '/analysis/ip/overview',
    method: 'get',
    params
  })
}

// 获取地域分布数据
export function getGeoDistribution(params) {
  return request({
    url: '/analysis/ip/geoDistribution',
    method: 'get',
    params
  })
}

// 获取IP关联分析数据
export function getIpAssociations(params) {
  return request({
    url: '/analysis/ip/associations',
    method: 'get',
    params
  })
}

// 获取共享账户详情
export function getSharedAccountDetails(params) {
  return request({
    url: '/analysis/ip/sharedAccounts',
    method: 'get',
    params
  })
}

// 获取风险IP列表
export function getRiskIps(params) {
  return request({
    url: '/analysis/ip/riskIps',
    method: 'get',
    params
  })
}

// 获取IP分析明细数据
export function getIpDetails(params) {
  return request({
    url: '/analysis/ip/details',
    method: 'get',
    params
  })
}
// 获取IP分析明细数据
export function updateIP(params) {
  return request({
    url: '/fund/flow/updateip',
    method: 'get',
    params
  })
}