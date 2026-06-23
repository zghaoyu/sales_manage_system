const ACCESS_TOKEN_KEY = 'xj_spm_mobile_access_token'
const REFRESH_TOKEN_KEY = 'xj_spm_mobile_refresh_token'
const CURRENT_USER_KEY = 'xj_spm_mobile_current_user'
const PERMISSION_SUMMARY_KEY = 'xj_spm_mobile_permission_summary'

/**
 * 读取移动端登录 token。
 *
 * @returns {string} 当前缓存的 access token，未登录时返回空字符串。
 */
export function getAccessToken() {
  return uni.getStorageSync(ACCESS_TOKEN_KEY) || ''
}

/**
 * 保存移动端登录 token。
 *
 * @param {string} accessToken 网关鉴权使用的 access token。
 * @returns {void}
 */
export function setAccessToken(accessToken) {
  uni.setStorageSync(ACCESS_TOKEN_KEY, accessToken)
}

/**
 * 读取 refresh token。
 *
 * @returns {string} 当前缓存的 refresh token。
 */
export function getRefreshToken() {
  return uni.getStorageSync(REFRESH_TOKEN_KEY) || ''
}

/**
 * 保存 refresh token。
 *
 * @param {string} refreshToken 登录刷新令牌。
 * @returns {void}
 */
export function setRefreshToken(refreshToken) {
  uni.setStorageSync(REFRESH_TOKEN_KEY, refreshToken || '')
}

/**
 * 读取当前登录用户缓存。
 *
 * @returns {object|null} 当前用户信息。
 */
export function getCurrentUserCache() {
  return uni.getStorageSync(CURRENT_USER_KEY) || null
}

/**
 * 保存当前登录用户缓存。
 *
 * @param {object} user 当前用户信息。
 * @returns {void}
 */
export function setCurrentUserCache(user) {
  uni.setStorageSync(CURRENT_USER_KEY, user || null)
}

/**
 * 读取当前权限摘要缓存。
 *
 * @returns {object|null} 当前权限摘要。
 */
export function getPermissionSummaryCache() {
  return uni.getStorageSync(PERMISSION_SUMMARY_KEY) || null
}

/**
 * 保存当前权限摘要缓存。
 *
 * @param {object} permissionSummary 当前用户权限摘要。
 * @returns {void}
 */
export function setPermissionSummaryCache(permissionSummary) {
  uni.setStorageSync(PERMISSION_SUMMARY_KEY, permissionSummary || null)
}

/**
 * 清理移动端登录态。
 *
 * @returns {void}
 */
export function clearAccessToken() {
  uni.removeStorageSync(ACCESS_TOKEN_KEY)
  uni.removeStorageSync(REFRESH_TOKEN_KEY)
  uni.removeStorageSync(CURRENT_USER_KEY)
  uni.removeStorageSync(PERMISSION_SUMMARY_KEY)
}
