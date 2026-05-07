import axios from 'axios'
import { message } from 'ant-design-vue'
import router from '@/router'

const service = axios.create({
    baseURL: '/api',
    timeout: 10000
})

// Request interceptor
service.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    error => {
        console.error('Request error:', error)
        return Promise.reject(error)
    }
)

// Response interceptor
service.interceptors.response.use(
    response => {
        const res = response.data

        if (res.code !== 200) {
            message.error(res.message || '请求失败')

            // Handle specific error codes
            if (res.code === 401) {
                localStorage.removeItem('token')
                localStorage.removeItem('user')
                router.push('/login')
            }

            return Promise.reject(new Error(res.message || 'Error'))
        }

        return res
    },
    error => {
        console.error('Response error:', error)

        if (error.response) {
            const { status, data } = error.response

            switch (status) {
                case 401:
                    message.error('登录已过期，请重新登录')
                    localStorage.removeItem('token')
                    localStorage.removeItem('user')
                    router.push('/login')
                    break
                case 403:
                    message.error('没有权限访问')
                    break
                case 404:
                    message.error('请求的资源不存在')
                    break
                case 500:
                    message.error(data?.message || '服务器内部错误')
                    break
                default:
                    message.error(data?.message || '请求失败')
            }
        } else if (error.request) {
            message.error('网络连接失败，请检查网络')
        } else {
            message.error('请求发生错误')
        }

        return Promise.reject(error)
    }
)

export default service
