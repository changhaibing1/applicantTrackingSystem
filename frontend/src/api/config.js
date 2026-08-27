import request from '@/utils/request'

export const getAllConfig = () => {
  return request({
    url: '/config/all',
    method: 'get'
  })
}

export const updateConfig = (data) => {
  return request({
    url: '/config',
    method: 'put',
    data
  })
}

export const getExcelTemplate = () => {
  return request({
    url: '/excel/template',
    method: 'get'
  })
}

export const downloadTemplate = () => {
  return request({
    url: '/excel/template/download',
    method: 'get',
    responseType: 'blob'
  })
}