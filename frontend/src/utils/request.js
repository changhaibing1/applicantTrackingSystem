import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_API_BASE_URL,
  timeout: 15000
})

service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Token'] = token
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  response => {
    const contentType = response.headers['content-type'] || response.headers['Content-Type']
    if (response.config.responseType === 'blob' || (contentType && (contentType.includes('application/octet-stream') || 
        contentType.includes('application/vnd.openxmlformats-officedocument.spreadsheetml.sheet')))) {
      return response.data
    }
    const res = response.data
    if (res.code === 200) {
      return res
    } else if (res.code === 401) {
      ElMessage.error('登录已过期，请重新登录')
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      window.location.href = '/login'
      return Promise.reject(new Error('登录已过期'))
    } else if (res.code === 403) {
      ElMessage.error(res.msg || '无权限访问')
      return Promise.reject(new Error(res.msg || '无权限'))
    } else {
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
  },
  error => {
    if (error.response) {
      const status = error.response.status
      const config = error.response.config
      
      if (config.responseType === 'blob') {
        return new Promise((resolve, reject) => {
          const reader = new FileReader()
          reader.onload = () => {
            try {
              const res = JSON.parse(reader.result)
              if (res.code === 401) {
                ElMessage.error('登录已过期，请重新登录')
                localStorage.removeItem('token')
                localStorage.removeItem('userInfo')
                window.location.href = '/login'
              } else if (res.code === 403) {
                ElMessage.error(res.msg || '无权限访问')
              } else {
                ElMessage.error(res.msg || '请求失败')
              }
              reject(new Error(res.msg || '请求失败'))
            } catch (e) {
              reject(error)
            }
          }
          reader.onerror = () => {
            reject(error)
          }
          reader.readAsText(error.response.data)
        })
      }
      
      switch (status) {
        case 401:
          ElMessage.error('登录已过期，请重新登录')
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          window.location.href = '/login'
          break
        case 403:
          try {
            const res = JSON.parse(error.response.data)
            ElMessage.error(res.msg || '无权限访问')
          } catch (e) {
            ElMessage.error('无权限访问')
          }
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error('请求异常')
      }
    } else {
      ElMessage.error('网络连接失败')
    }
    return Promise.reject(error)
  }
)

export default service
