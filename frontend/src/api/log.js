import request from '@/utils/request'

export const getOperLogList = (params) => {
  return request({
    url: '/log/current',
    method: 'get',
    params
  })
}

export const queryLogList = (params) => {
  return request({
    url: '/log/current',
    method: 'get',
    params
  })
}

export const getArchiveLogList = (params) => {
  return request({
    url: '/log/archive',
    method: 'get',
    params
  })
}

export const getLogDetail = (logId) => {
  return request({
    url: `/log/${logId}`,
    method: 'get'
  })
}

export const exportLogs = (params) => {
  return request({
    url: '/log/current/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export const exportCurrentLog = (params) => {
  return request({
    url: '/log/current/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export const exportArchiveLog = (params) => {
  return request({
    url: '/log/archive/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}