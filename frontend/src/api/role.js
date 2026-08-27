import request from '@/utils/request'

export const getRoleList = () => {
  return request({
    url: '/permission/role/list',
    method: 'get'
  })
}

export const getRoleListPage = (params) => {
  return request({
    url: '/permission/role/list/page',
    method: 'get',
    params
  })
}

export const getRoleById = (roleId) => {
  return request({
    url: `/permission/role/${roleId}`,
    method: 'get'
  })
}

export const createRole = (data) => {
  return request({
    url: '/permission/role',
    method: 'post',
    data
  })
}

export const updateRole = (roleId, data) => {
  return request({
    url: `/permission/role/${roleId}`,
    method: 'put',
    data
  })
}

export const deleteRole = (roleId) => {
  return request({
    url: `/permission/role/${roleId}`,
    method: 'delete'
  })
}

export const getMenuTree = () => {
  return request({
    url: '/permission/menu/tree',
    method: 'get'
  })
}

export const assignMenu = (roleId, menuIds) => {
  return request({
    url: `/permission/role/${roleId}/menu`,
    method: 'post',
    data: { menuIds }
  })
}

export const getRoleMenuIds = (roleId) => {
  return request({
    url: `/permission/role/${roleId}/menu`,
    method: 'get'
  })
}