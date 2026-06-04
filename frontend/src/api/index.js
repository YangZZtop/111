import axios from 'axios'
import { ElMessage } from 'element-plus'

// 网关地址，可通过 .env 中的 VITE_API_BASE 覆盖
const baseURL = (import.meta.env.VITE_API_BASE || 'http://localhost:8080') + '/api'

const http = axios.create({ baseURL, timeout: 10000 })

// 请求拦截：携带读者/管理员 token
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers['Authorization'] = token
  return config
})

// 响应拦截：统一处理后端 R<T> 结构
http.interceptors.response.use(
  (resp) => {
    const data = resp.data
    if (data && typeof data.code !== 'undefined') {
      if (data.success) return data
      ElMessage.error(data.message || '请求失败')
      return Promise.reject(data)
    }
    return resp
  },
  (error) => {
    const msg = error?.response?.data?.message || error.message || '网络异常'
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export const userApi = {
  register: (body) => http.post('/user/register', body),
  login: (body) => http.post('/user/login', body),
  getById: (id) => http.get(`/user/${id}`)
}

export const bookApi = {
  page: (params) => http.get('/book/page', { params }),
  getById: (id) => http.get(`/book/${id}`),
  save: (body) => http.post('/book', body),
  remove: (id) => http.delete(`/book/${id}`),
  notice: () => http.get('/book/notice')
}

export const borrowApi = {
  borrow: (body) => http.post('/borrow', body),
  returnBook: (id) => http.put(`/borrow/${id}/return`),
  page: (params) => http.get('/borrow/page', { params })
}

export const fileApi = {
  upload: (formData) =>
    http.post('/file/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
}

export default http
