import request from '@/utils/request'

export const getDashboardOverview = (params) => {
  return request({
    url: '/dashboard/overview',
    method: 'get',
    params
  })
}

export const getDashboardSupplierCv = (params) => {
  return request({
    url: '/dashboard/supplierCv',
    method: 'get',
    params
  })
}

export const getDashboardConversionRate = (params) => {
  return request({
    url: '/dashboard/conversionRate',
    method: 'get',
    params
  })
}

export const getDashboardPoolRatio = (params) => {
  return request({
    url: '/dashboard/poolRatio',
    method: 'get',
    params
  })
}

export const getDashboardMonthTrend = (params) => {
  return request({
    url: '/dashboard/monthTrend',
    method: 'get',
    params
  })
}