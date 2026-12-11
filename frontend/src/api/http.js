import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const http = axios.create({
  baseURL: '/api',
  timeout: 15000
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${token}`
    config.headers['X-Token'] = token
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && typeof res.code !== 'undefined') {
      if (res.code === 0) {
        return res.data
      }
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '业务失败'))
    }
    return res
  },
  (error) => {
    const responseData = error.response && error.response.data
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      router.push('/login')
      return Promise.reject(error)
    }
    // 优先展示后端统一返回体里的业务提示，避免非 2xx 时丢失具体原因
    const message = (responseData && responseData.message) || error.message || '网络错误'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default http
