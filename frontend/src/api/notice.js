import request from '@/utils/request'

export const addNotice = (data) => {
  return request({
    url: '/system/notice/add',
    method: 'post',
    data
  })
}

export const updateNotice = (data) => {
  return request({
    url: '/system/notice/update',
    method: 'put',
    data
  })
}

export const deleteNotice = (id) => {
  return request({
    url: `/system/notice/delete/${id}`,
    method: 'delete'
  })
}

export const getNoticeDetail = (id) => {
  return request({
    url: `/system/notice/get/${id}`,
    method: 'get'
  })
}

export const getNoticePage = (params) => {
  return request({
    url: '/system/notice/page',
    method: 'get',
    params
  })
}

export const getUserNoticeList = () => {
  return request({
    url: '/system/notice/user/list',
    method: 'get'
  })
}

export const publishNotice = (id) => {
  return request({
    url: `/system/notice/publish/${id}`,
    method: 'put'
  })
}

export const cancelNotice = (id) => {
  return request({
    url: `/system/notice/cancel/${id}`,
    method: 'put'
  })
}

export const readNotice = (noticeId) => {
  return request({
    url: `/system/notice/read/${noticeId}`,
    method: 'put'
  })
}

export const getUnreadCount = () => {
  return request({
    url: '/system/notice/unread/count',
    method: 'get'
  })
}

export const getNoticeSupplierList = (params) => {
  return request({
    url: '/system/notice/suppliers',
    method: 'get',
    params
  })
}

export const getSupplierNamesByIds = (ids) => {
  return request({
    url: '/system/notice/suppliers/names',
    method: 'get',
    params: { ids }
  })
}

export const uploadNoticeFile = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/system/notice/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const downloadNoticeFile = (fileUrl, fileName, noticeId) => {
  return request({
    url: '/system/notice/download',
    method: 'get',
    params: { fileUrl, fileName, noticeId },
    responseType: 'blob'
  })
}