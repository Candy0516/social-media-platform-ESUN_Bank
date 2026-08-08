import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export function errorMessage(error) {
  const response = error?.response?.data
  if (response?.fieldErrors && Object.keys(response.fieldErrors).length > 0) {
    return Object.values(response.fieldErrors).join('、')
  }
  return response?.message || error?.message || '操作失敗，請稍後再試'
}

export default api
