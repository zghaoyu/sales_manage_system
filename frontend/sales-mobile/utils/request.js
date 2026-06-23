import { API_BASE_URL } from '../config/env'
import { clearAccessToken, getAccessToken } from './token'

/**
 * 发送后端 API 请求。
 *
 * @param {object} options 请求配置。
 * @param {string} options.url `/api/v1` 开头的网关路径。
 * @param {string} [options.method] HTTP 方法。
 * @param {object} [options.data] 请求体或查询参数。
 * @param {object} [options.header] 额外请求头。
 * @returns {Promise<any>} 后端 ApiResponse.data。
 */
export function request(options) {
  const token = getAccessToken()

  return new Promise((resolve, reject) => {
    uni.request({
      url: `${API_BASE_URL}${options.url}`,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...(options.header || {})
      },
      success: (response) => {
        const body = response.data || {}

        if (response.statusCode === 401) {
          clearAccessToken()
          uni.reLaunch({ url: '/pages/auth/login/index' })
          reject(new Error(body.message || '登录已过期'))
          return
        }

        if (response.statusCode < 200 || response.statusCode >= 300) {
          reject(new Error(body.message || '请求失败'))
          return
        }

        // WHY: 后端统一返回 ApiResponse，页面只关心 data；兼容网关文档或静态资源偶发返回裸对象。
        if (Object.prototype.hasOwnProperty.call(body, 'code')) {
          if (body.code === 0) {
            resolve(body.data)
            return
          }
          reject(new Error(body.message || '业务处理失败'))
          return
        }

        resolve(body)
      },
      fail: (error) => {
        reject(error)
      }
    })
  })
}
