import request from '@/utils/request'

export const getContractList = (params) => {
  return request({
    url: '/contract/list',
    method: 'get',
    params
  })
}

export const addContract = (data) => {
  return request({
    url: '/contract/add',
    method: 'post',
    data
  })
}

export const updateContract = (data) => {
  return request({
    url: '/contract/update',
    method: 'put',
    data
  })
}

export const deleteContract = (id) => {
  return request({
    url: `/contract/${id}`,
    method: 'delete'
  })
}

export const batchImportContracts = (data) => {
  return request({
    url: '/contract/batchImport',
    method: 'post',
    data
  })
}

export const downloadContractTemplate = () => {
  return request({
    url: '/contract/downloadTemplate',
    method: 'get',
    responseType: 'blob'
  })
}