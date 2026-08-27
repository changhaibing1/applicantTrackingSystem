import axios from 'axios'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_API_BASE_URL,
  timeout: 30000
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
    const config = response.config
    if (config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
  },
  error => {
    return Promise.reject(error)
  }
)

export const batchImport = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return service({
    url: '/excel/import',
    method: 'post',
    data: formData
  })
}

export const downloadErrorLog = (fileName) => {
  return service({
    url: '/excel/errorLog/download',
    method: 'get',
    params: { fileName },
    responseType: 'blob'
  })
}

export const exportDetailReport = (params) => {
  return service({
    url: '/excel/export/detail',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export const exportSummaryReport = (params) => {
  return service({
    url: '/excel/export/summary',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

export const downloadImportTemplate = () => {
  return service({
    url: '/excel/template/download',
    method: 'get',
    responseType: 'blob'
  })
}

export const saveTemplate = (data) => {
  return service({
    url: '/excel/template/save',
    method: 'post',
    params: data
  })
}

export const getTemplateList = () => {
  return service({
    url: '/excel/template/list',
    method: 'get'
  })
}

export const getTemplateById = (templateId) => {
  return service({
    url: '/excel/template/detail',
    method: 'get',
    params: { templateId }
  })
}

export const deleteTemplate = (templateId) => {
  return service({
    url: '/excel/template/delete',
    method: 'delete',
    params: { templateId }
  })
}
