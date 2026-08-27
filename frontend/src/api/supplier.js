import request from '@/utils/request'

export const getSupplierList = (params) => {
  return request({
    url: '/supplier/list',
    method: 'get',
    params
  })
}

export const getSupplierSelfInfo = () => {
  return request({
    url: '/supplier/selfInfo',
    method: 'get'
  })
}

export const getSupplierById = (id) => {
  return request({
    url: `/supplier/${id}`,
    method: 'get'
  })
}

export const createSupplier = (data) => {
  return request({
    url: '/supplier/add',
    method: 'post',
    data
  })
}

export const updateSupplier = (id, data) => {
  return request({
    url: '/supplier/update',
    method: 'put',
    data: { ...data, supplierId: id }
  })
}

export const deleteSupplier = (id) => {
  return request({
    url: `/supplier/${id}`,
    method: 'delete'
  })
}

export const updateSupplierStatus = (id, status) => {
  return request({
    url: '/supplier/status',
    method: 'put',
    data: { supplierId: id, status }
  })
}

export const getRegisterList = (params) => {
  return request({
    url: '/supplier/register/list',
    method: 'get',
    params
  })
}

export const approveRegister = (id, status) => {
  return request({
    url: '/supplier/audit',
    method: 'put',
    data: { regId: id, auditStatus: status === 1 ? 1 : 2, auditRemark: status === 1 ? '审核通过' : '审核驳回' }
  })
}

export const registerSupplier = (data) => {
  return request({
    url: '/supplier/register',
    method: 'post',
    data
  })
}