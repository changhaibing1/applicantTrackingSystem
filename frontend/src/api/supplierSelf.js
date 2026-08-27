import request from '@/utils/request'

export const getSelfInfo = () => {
  return request({
    url: '/api/supplier/selfInfo',
    method: 'get'
  })
}