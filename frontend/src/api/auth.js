import request from '@/utils/request'

export const login = (data) => {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export const logout = () => {
  return request({
    url: '/auth/logout',
    method: 'get'
  })
}

export const getSmsCode = (data) => {
  return request({
    url: '/auth/smsCode',
    method: 'post',
    data
  })
}

export const smsLogin = (data) => {
  return request({
    url: '/auth/smsLogin',
    method: 'post',
    data
  })
}

export const resetPwd = (data) => {
  return request({
    url: '/auth/resetPwd',
    method: 'post',
    data
  })
}

export const getCurrentUserMenu = () => {
  return request({
    url: '/permission/menu/current',
    method: 'get'
  })
}

export const getCurrentUserPermissions = () => {
  return request({
    url: '/permission/permissions',
    method: 'get'
  })
}

export const getUserInfo = () => {
  return request({
    url: '/auth/user/info',
    method: 'get'
  })
}

export const changePwd = (data) => {
  return request({
    url: '/auth/user/changePwd',
    method: 'post',
    data
  })
}

export const getSecurityInfo = () => {
  return request({
    url: '/auth/user/security',
    method: 'get'
  })
}

export const sendVerifyCode = (data) => {
  return request({
    url: '/auth/user/sendCode',
    method: 'post',
    data
  })
}

export const changePhone = (data) => {
  return request({
    url: '/auth/user/changePhone',
    method: 'post',
    data
  })
}

export const changeEmail = (data) => {
  return request({
    url: '/auth/user/changeEmail',
    method: 'post',
    data
  })
}

export const deactivateAccount = (data) => {
  return request({
    url: '/auth/user/deactivate',
    method: 'post',
    data
  })
}
