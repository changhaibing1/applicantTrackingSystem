import request from '@/utils/request'

export const getArchiveList = (params) => {
  return request({
    url: '/archive/recruit/list',
    method: 'get',
    params
  })
}

export const getArchiveById = (id) => {
  return request({
    url: `/archive/recruit/${id}`,
    method: 'get'
  })
}

export const exportArchive = (params) => {
  return request({
    url: '/archive/recruit/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export const getArchiveStats = () => {
  return request({
    url: '/archive/recruit/stats',
    method: 'get'
  })
}

export const executeArchive = (data) => {
  return request({
    url: '/archive/recruit',
    method: 'post',
    data
  })
}