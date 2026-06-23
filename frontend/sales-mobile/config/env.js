/**
 * 移动端运行环境配置。
 *
 * WHY: 飞书 H5 通常由网关同源代理后端接口；本地 localhost 调试才默认走 8080。
 */
export const API_BASE_URL = process.env.VUE_APP_API_BASE_URL || defaultApiBaseUrl()
export const FEISHU_APP_ID = process.env.VUE_APP_FEISHU_APP_ID || 'cli_aabf3c2156f89bb4'

function defaultApiBaseUrl() {
  if (typeof window === 'undefined' || !window.location) {
    return 'http://127.0.0.1:8080'
  }
  const hostname = window.location.hostname
  if (hostname === 'localhost' || hostname === '127.0.0.1') {
    return 'http://127.0.0.1:8080'
  }
  return ''
}
