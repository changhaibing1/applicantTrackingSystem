import request from '@/utils/request'

export const getResourcePoolList = () => {
  return request({
    url: '/resourcePool/list',
    method: 'get'
  })
}

export const getResourcePoolById = (id) => {
  return request({
    url: `/resourcePool/${id}`,
    method: 'get'
  })
}

export const addResourcePool = (data) => {
  return request({
    url: '/resourcePool/add',
    method: 'post',
    data
  })
}

export const updateResourcePool = (data) => {
  return request({
    url: '/resourcePool/update',
    method: 'put',
    data
  })
}

export const deleteResourcePool = (id) => {
  return request({
    url: `/resourcePool/${id}`,
    method: 'delete'
  })
}