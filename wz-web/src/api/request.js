import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { mockRequest } from '@/mock'

/**
 * 是否使用内置 Mock 数据：
 *  - 在 .env 中设置 VITE_USE_MOCK=true（默认）
 *  - 如需连接真实 Spring Boot 后端，改为 false 并启动 wz-server
 */
export const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

const request = axios.create({
  baseURL: '',
  timeout: 15000
})

// ============================================================
// Mock 适配器：拦截所有请求，交由前端 Mock 服务处理
// ============================================================
if (USE_MOCK) {
  request.defaults.adapter = async (config) => {
    let data = config.data
    if (typeof data === 'string') {
      try {
        data = JSON.parse(data)
      } catch {
        data = undefined
      }
    }

    const headers = config.headers || {}
    const authorization =
      typeof headers.get === 'function' ? headers.get('Authorization') : headers.Authorization

    const result = await mockRequest({
      url: config.url,
      method: (config.method || 'get').toLowerCase(),
      data,
      params: config.params,
      headers: { Authorization: authorization }
    })

    return {
      data: result,
      status: 200,
      statusText: 'OK',
      headers: {},
      config,
      request: {}
    }
  }
}

// ============================================================
// 请求拦截：附加 token，并统一分页参数名
// ============================================================
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('wz_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    // 后端分页接口使用 pageNum，前端各页面统一传 page，这里做一次转换
    if (config.params) {
      const { page, ...rest } = config.params
      config.params = {
        ...rest,
        pageNum: config.params.pageNum ?? page
      }
    }

    return config
  },
  (error) => Promise.reject(error)
)

// ============================================================
// 响应拦截：统一解包与错误处理
// ============================================================
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && res.code === 200) return res

    if (res && res.code === 401) {
      localStorage.removeItem('wz_token')
      if (router.currentRoute.value.path !== '/login') {
        router.push('/login')
        ElMessage.error('登录已过期，请重新登录')
      }
      return Promise.reject(new Error(res.msg || '登录已过期'))
    }

    return Promise.reject(new Error(res?.msg || '请求失败'))
  },
  (error) => {
    const status = error.response?.status
    const msg = error.response?.data?.msg || error.response?.data?.message
    if (status === 401) {
      localStorage.removeItem('wz_token')
      if (router.currentRoute.value.path !== '/login') {
        router.push('/login')
        ElMessage.error('登录已过期，请重新登录')
      }
    } else if (msg) {
      ElMessage.error(msg)
    } else if (!error.response) {
      ElMessage.error('网络连接失败，请检查后端是否启动')
    }
    return Promise.reject(error)
  }
)

export default request
