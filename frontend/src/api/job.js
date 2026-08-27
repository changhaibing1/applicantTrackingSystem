import request from '@/utils/request'

export const getJobList = (params) => {
  return request({
    url: '/job/list',
    method: 'get',
    params
  })
}

export const getJobById = (id) => {
  return request({
    url: `/job/${id}`,
    method: 'get'
  })
}

export const createJob = (data) => {
  return request({
    url: '/job/add',
    method: 'post',
    data
  })
}

export const updateJob = (id, data) => {
  return request({
    url: '/job/update',
    method: 'put',
    data: { jobId: id, ...data }
  })
}

export const deleteJob = (id) => {
  return request({
    url: `/job/${id}`,
    method: 'delete'
  })
}

export const batchImportJobs = (data) => {
  return request({
    url: '/job/batchImport',
    method: 'post',
    data
  })
}

export const downloadJobTemplate = () => {
  return request({
    url: '/job/downloadTemplate',
    method: 'get',
    responseType: 'blob'
  })
}