import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const message = error.response?.data?.message ?? error.message
    return Promise.reject(new Error(message))
  },
)

export const getHealth = () => api.get('/health').then((response) => response.data)

export const createShortUrl = (url) => api.post('/urls', { url }).then((response) => response.data)

export const getUrls = () => api.get('/urls').then((response) => response.data)

export default api
