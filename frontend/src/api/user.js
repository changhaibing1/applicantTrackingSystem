import request from '@/utils/request'

export const getUserList = (params) => {
  return request({
    url: '/user/list',
    method: 'get',
    params
  })
}

export const getUserById = (userId) => {
  return request({
    url: `/user/${userId}`,
    method: 'get'
  })
}

export const addUser = (data) => {
  return request({
    url: '/user',
    method: 'post',
    data
  })
}

export const updateUser = (userId, data) => {
  return request({
    url: `/user/${userId}`,
    method: 'put',
    data
  })
}

export const deleteUser = (userId) => {
  return request({
    url: `/user/${userId}`,
    method: 'delete'
  })
}

export const assignUserRole = (userId, roleIds) => {
  return request({
    url: `/user/${userId}/role`,
    method: 'post',
    data: { roleIds }
  })
}

export const getRoleList = () => {
  return request({
    url: '/user/role/list',
    method: 'get'
  })
}