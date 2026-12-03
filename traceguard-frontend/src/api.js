
import axios from 'axios'

const api = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
    timeout: 12000
})

// Attach JWT token to every protected API request
api.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')

        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }

        return config
    },
    error => Promise.reject(error)
)

// Authentication APIs
export const registerUser = data =>
    api.post('/auth/register', data).then(r => r.data)

export const loginUser = data =>
    api.post('/auth/login', data).then(r => r.data)

// Monitoring APIs
export const getApis = () => api.get('/apis').then(r => r.data)

export const addApi = data =>
    api.post('/apis', data).then(r => r.data)

export const updateApi = (id, data) =>
    api.put(`/apis/${id}`, data).then(r => r.data)

export const deleteApi = id =>
    api.delete(`/apis/${id}`)

export const checkApi = id =>
    api.post(`/apis/${id}/check`).then(r => r.data)

export const getHistory = id =>
    api.get(`/apis/${id}/history`).then(r => r.data)

export const getDashboard = () =>
    api.get('/dashboard').then(r => r.data)

export const getRecent = () =>
    api.get('/checks/recent').then(r => r.data)
