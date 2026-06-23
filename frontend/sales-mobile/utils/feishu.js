import { FEISHU_APP_ID } from '../config/env'

const FEISHU_SDK_URL = 'https://lf-scm-cn.feishucdn.com/lark/op/h5-js-sdk-1.5.44.js'
const SDK_TIMEOUT_MS = 8000
let sdkReadyPromise

/**
 * 飞书 H5 JSAPI 适配层。
 *
 * 页面禁止直接调用飞书 SDK；真实签名、config 和免登 code 获取后续集中在这里替换。
 */
export async function getFeishuAuthCode() {
  if (!FEISHU_APP_ID) {
    throw new Error('未配置飞书 App ID')
  }

  await prepareFeishuSdk()

  const sdk = getFeishuSdk()
  const requestAccess = resolveRequestAccess(sdk)
  if (requestAccess) {
    try {
      return await requestCode(requestAccess, { appID: FEISHU_APP_ID, scopeList: [] })
    } catch (error) {
      if (!error || error.errno !== 103) {
        throw error
      }
    }
  }

  const requestAuthCode = resolveRequestAuthCode(sdk)
  if (!requestAuthCode) {
    throw new Error('当前飞书客户端不支持网页免登')
  }
  return requestCode(requestAuthCode, { appId: FEISHU_APP_ID })
}

/**
 * 加载飞书 H5 JSSDK，并等待客户端触发 ready。
 *
 * @returns {Promise<boolean>} 是否可以请求免登授权码。
 */
export function prepareFeishuSdk() {
  if (sdkReadyPromise) {
    return sdkReadyPromise
  }
  sdkReadyPromise = loadFeishuSdk()
    .then(waitForSdkReady)
    .then(() => Boolean(resolveRequestAccess(getFeishuSdk()) || resolveRequestAuthCode(getFeishuSdk())))
    .catch((error) => {
      sdkReadyPromise = null
      throw error
    })
  return sdkReadyPromise
}

/**
 * 判断当前页面是否运行在飞书容器中。
 *
 * @returns {boolean} 是否飞书环境。
 */
export function isFeishuRuntime() {
  const userAgent = typeof navigator !== 'undefined' ? navigator.userAgent : ''
  return /Lark|Feishu|LarkLocale|FeishuLocale/i.test(userAgent) || Boolean(resolveRequestAuthCode(getFeishuSdk()))
}

/**
 * 获取飞书/Lark JSBridge 诊断信息。
 *
 * @returns {object} 当前容器诊断信息。
 */
export function getFeishuRuntimeInfo() {
  const sdk = getFeishuSdk()
  return {
    isFeishu: isFeishuRuntime(),
    hasTt: Boolean(typeof window !== 'undefined' && window.tt),
    hasH5Sdk: Boolean(typeof window !== 'undefined' && window.h5sdk),
    canRequestAuthCode: Boolean(resolveRequestAccess(sdk) || resolveRequestAuthCode(sdk)),
    userAgent: typeof navigator !== 'undefined' ? navigator.userAgent : ''
  }
}

function getFeishuSdk() {
  if (typeof window === 'undefined') {
    return null
  }
  return window.tt || window.h5sdk || window.lark || null
}

function loadFeishuSdk() {
  if (typeof window === 'undefined' || typeof document === 'undefined') {
    return Promise.reject(new Error('当前环境不支持飞书 JSSDK'))
  }
  if (window.h5sdk && getFeishuSdk()) {
    return Promise.resolve()
  }

  return new Promise((resolve, reject) => {
    const existing = document.querySelector(`script[src="${FEISHU_SDK_URL}"]`)
    const script = existing || document.createElement('script')
    const timer = setTimeout(() => reject(new Error('飞书 JSSDK 加载超时')), SDK_TIMEOUT_MS)
    const complete = (callback) => {
      clearTimeout(timer)
      callback()
    }
    script.addEventListener('load', () => complete(resolve), { once: true })
    script.addEventListener('error', () => complete(() => reject(new Error('飞书 JSSDK 加载失败'))), { once: true })
    if (!existing) {
      script.src = FEISHU_SDK_URL
      script.async = true
      document.head.appendChild(script)
    }
  })
}

function waitForSdkReady() {
  if (typeof window === 'undefined' || !window.h5sdk || typeof window.h5sdk.ready !== 'function') {
    return Promise.resolve()
  }
  return new Promise((resolve, reject) => {
    const timer = setTimeout(() => reject(new Error('飞书 JSBridge 初始化超时')), SDK_TIMEOUT_MS)
    window.h5sdk.ready(() => {
      clearTimeout(timer)
      resolve()
    })
  })
}

function requestCode(request, options) {
  return new Promise((resolve, reject) => {
    request({
      ...options,
      success: (response) => {
        if (response && response.code) {
          resolve(response.code)
          return
        }
        reject(new Error('未获取到飞书授权码'))
      },
      fail: (response) => {
        const error = new Error(feishuErrorMessage(response))
        error.errno = response && response.errno
        reject(error)
      }
    })
  })
}

function feishuErrorMessage(response) {
  const detail = response && (response.errString || response.errMsg || response.message)
  const errno = response && response.errno
  if (/permission denied/i.test(detail || '')) {
    return `飞书拒绝授权${errno ? `（errno ${errno}）` : ''}，请检查当前访问 URL 是否已配置为网页应用重定向 URL 和 H5 可信域名`
  }
  return detail || `飞书授权失败${errno ? `（errno ${errno}）` : ''}`
}

function resolveRequestAccess(sdk) {
  if (!sdk || typeof sdk.requestAccess !== 'function') {
    return null
  }
  return sdk.requestAccess.bind(sdk)
}

function resolveRequestAuthCode(sdk) {
  if (!sdk) {
    return null
  }
  if (typeof sdk.requestAuthCode === 'function') {
    return sdk.requestAuthCode.bind(sdk)
  }
  if (sdk.biz && sdk.biz.user && typeof sdk.biz.user.requestAuthCode === 'function') {
    return sdk.biz.user.requestAuthCode.bind(sdk.biz.user)
  }
  return null
}
