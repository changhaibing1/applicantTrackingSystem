import request from '@/utils/request'

export const getWarnMsgList = (params) => {
  return request({
    url: '/warn/msg/list',
    method: 'get',
    params
  })
}

export const getWarnMsgById = (id) => {
  return request({
    url: `/warn/msg/${id}`,
    method: 'get'
  })
}

export const markAsRead = (id) => {
  return request({
    url: `/warn/msg/${id}/read`,
    method: 'put'
  })
}

export const markAllRead = (params) => {
  return request({
    url: '/warn/msg/read-all',
    method: 'put',
    params
  })
}

export const getUnreadCount = () => {
  return request({
    url: '/warn/msg/unreadCount',
    method: 'get'
  })
}

export const getTotalUnreadCount = () => {
  return request({
    url: '/warn/msg/totalUnreadCount',
    method: 'get'
  })
}

export const getWarnConfig = () => {
  return request({
    url: '/warn/config',
    method: 'get'
  })
}

export const updateWarnConfig = (data) => {
  return request({
    url: '/warn/config',
    method: 'put',
    data
  })
}

export const getAggregateMsgList = (params) => {
  return request({
    url: '/warn/msg/aggregate',
    method: 'get',
    params
  })
}

export const markAggregateRead = (type, id) => {
  return request({
    url: `/warn/msg/${type}/${id}/read`,
    method: 'put'
  })
}