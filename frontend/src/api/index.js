import axios from 'axios'
import { useAuthStore } from '../store/authStore'
import router from '../router'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' }
})

// 請求攔截器：自動附帶 JWT Token
api.interceptors.request.use(config => {
  const authStore = useAuthStore()
  if (authStore.token) {
    config.headers['Authorization'] = `Bearer ${authStore.token}`
  }
  return config
})

// 回應攔截器：統一錯誤處理
api.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      const authStore = useAuthStore()
      authStore.logout()
      router.push('/login')
    }
    return Promise.reject(error.response?.data || error)
  }
)

// --- Auth ---
export const register = (data) => api.post('/auth/register', data)
export const login    = (data) => api.post('/auth/login',    data)

// --- Books ---
export const listBooks     = ()     => api.get('/books')
export const listInventory = (isbn) => api.get(`/books/${isbn}/inventory`)

// --- Borrow ---
export const borrowBook = (inventoryId) => api.post('/borrow', { inventoryId })
export const returnBook = (inventoryId) => api.post('/return', { inventoryId })
export const getRecords = ()            => api.get('/records')

export default api
