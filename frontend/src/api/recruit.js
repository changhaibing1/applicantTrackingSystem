import request from '@/utils/request'

export const getRecruitList = (params) => {
  return request({
    url: '/recruit/list',
    method: 'get',
    params
  })
}

export const getRecruitById = (id) => {
  return request({
    url: `/recruit/${id}`,
    method: 'get'
  })
}

export const createRecruit = (data) => {
  return request({
    url: '/admin/recruit/',
    method: 'post',
    data
  })
}

export const updateRecruit = (id, data) => {
  return request({
    url: `/recruit/${id}`,
    method: 'put',
    data
  })
}

export const deleteRecruit = (id) => {
  return request({
    url: `/recruit/${id}`,
    method: 'delete'
  })
}

export const submitRecruit = (id) => {
  return request({
    url: `/recruit/${id}/submit`,
    method: 'put'
  })
}

export const batchCorrect = (data) => {
  return request({
    url: '/admin/recruit/batch-correct',
    method: 'put',
    data
  })
}

export const adminUpdateRecruit = (id, data) => {
  return request({
    url: `/admin/recruit/${id}`,
    method: 'put',
    data
  })
}

export const adminDeleteRecruit = (id) => {
  return request({
    url: `/admin/recruit/${id}`,
    method: 'delete'
  })
}

export const saveDraft = (data) => {
  return request({
    url: '/recruit/draft/save',
    method: 'post',
    data
  })
}

export const getDraftByJob = (jobId) => {
  return request({
    url: '/recruit/draft/getByJob',
    method: 'get',
    params: { jobId }
  })
}

export const submit = (data) => {
  return request({
    url: '/recruit/submit',
    method: 'post',
    data
  })
}

export const getAdminRecruitList = (params) => {
  return request({
    url: '/admin/recruit/list',
    method: 'get',
    params
  })
}

export const getResourcePoolList = () => {
  return request({
    url: '/resourcePool/list',
    method: 'get'
  })
}