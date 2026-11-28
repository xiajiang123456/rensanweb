import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const request = axios.create({
  baseURL: '/api',
  timeout: 20000
})

request.interceptors.request.use((config) => {
  const store = useUserStore()
  if (store.token) {
    config.headers.Authorization = `Bearer ${store.token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body === 'object' && body.code !== 200) {
      const message = body.message || '请求失败'
      ElMessage.error(message)
      return Promise.reject(new Error(message))
    }
    return body && typeof body === 'object' && 'data' in body ? body.data : body
  },
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      const store = useUserStore()
      store.logout()
      if (window.location.pathname !== '/login') {
        window.location.assign('/login')
      }
    } else {
      const message = error.response?.data?.message || error.message || '网络异常'
      ElMessage.error(message)
    }
    return Promise.reject(error)
  }
)

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  me: () => request.get('/auth/me'),
  logout: () => request.post('/auth/logout')
}

export const videoApi = {
  list: (params) => request.get('/videos', { params }),
  hot: () => request.get('/videos/hot'),
  detail: (id) => request.get(`/videos/${id}`),
  like: (id) => request.post(`/videos/${id}/like`)
}

export const categoryApi = {
  list: () => request.get('/categories')
}

export const adminApi = {
  videos: (params) => request.get('/admin/videos', { params }),
  addVideo: (data) => request.post('/admin/videos', data),
  updateVideo: (id, data) => request.put(`/admin/videos/${id}`, data),
  deleteVideo: (id) => request.delete(`/admin/videos/${id}`),
  categories: () => request.get('/admin/categories'),
  addCategory: (data) => request.post('/admin/categories', data),
  updateCategory: (id, data) => request.put(`/admin/categories/${id}`, data),
  deleteCategory: (id) => request.delete(`/admin/categories/${id}`),
  users: () => request.get('/admin/users'),
  deleteUser: (id) => request.delete(`/admin/users/${id}`),
  stats: () => request.get('/admin/stats')
}

export default request
