import request from '@/utils/request'

export const overview = (params) => {
  return request({
    url: '/stat/overview',
    method: 'get',
    params
  })
}

export const getSupplierSummary = (params) => {
  return request({
    url: '/stat/supplier',
    method: 'get',
    params
  })
}

export const getPoolSummary = (params) => {
  return request({
    url: '/stat/pool',
    method: 'get',
    params
  })
}

export const getXinchuangSummary = (params) => {
  return request({
    url: '/stat/xinchuang',
    method: 'get',
    params
  })
}

export const getContractSummary = (params) => {
  return request({
    url: '/stat/contract',
    method: 'get',
    params
  })
}

export const getMonthSummary = (params) => {
  return request({
    url: '/stat/month',
    method: 'get',
    params
  })
}

export const getChartData = (params) => {
  return request({
    url: '/chart/data',
    method: 'get',
    params
  })
}

export const exportStatReport = (params) => {
  return request({
    url: '/stat/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export const getResourcePoolSummary = (params) => {
  return request({
    url: '/stat/poolSummary',
    method: 'get',
    params
  })
}

export const exportResourcePoolSummary = (params) => {
  return request({
    url: '/stat/poolSummary/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}