import { request } from '../utils/request'
import {
  setAccessToken,
  setCurrentUserCache,
  setPermissionSummaryCache,
  setRefreshToken
} from '../utils/token'

/**
 * 使用飞书授权码登录。
 *
 * @param {string} code 飞书免登授权码。
 * @returns {Promise<object>} 登录响应。
 */
export async function loginByFeishuCode(code) {
  const loginResult = await request({
    url: '/api/v1/auth/feishu/login',
    method: 'POST',
    data: { code, deviceType: 'MOBILE' }
  })

  return hydrateLoginContext(loginResult)
}

export async function loginBySfaToken(sfaToken) {
  const loginResult = await request({
    url: '/api/v1/auth/sfa/token-exchange',
    method: 'POST',
    data: { sfaToken, deviceType: 'MOBILE' }
  })

  return hydrateLoginContext(loginResult)
}

export async function loginBySms(mobile, code) {
  const loginResult = await request({
    url: '/api/v1/auth/sms/login',
    method: 'POST',
    data: { mobile, code, deviceType: 'MOBILE' }
  })

  return hydrateLoginContext(loginResult)
}

/**
 * 查询当前登录用户。
 *
 * @returns {Promise<object>} 当前用户摘要。
 */
export function getCurrentUser() {
  return request({
    url: '/api/v1/auth/current-user'
  })
}

export function getCurrentOrgUser() {
  return request({
    url: '/api/v1/org/users/current'
  })
}

/**
 * 查询当前用户权限摘要。
 *
 * @returns {Promise<object>} 权限摘要。
 */
export function getPermissionSummary() {
  return request({
    url: '/api/v1/auth/permission-summary'
  })
}

async function hydrateLoginContext(loginResult) {
  const accessToken = loginResult && (loginResult.accessToken || loginResult.token)
  const refreshToken = loginResult && loginResult.refreshToken
  if (!accessToken) {
    throw new Error('登录响应缺少 accessToken')
  }

  setAccessToken(accessToken)
  setRefreshToken(refreshToken || '')

  const initialUser = loginResult.currentUser || loginResult.userInfo || loginResult.user || {}
  setCurrentUserCache(normalizeUser(initialUser, null))

  const [currentUser, permissionSummary] = await Promise.all([
    getCurrentOrgUser().catch(() => getCurrentUser()),
    getPermissionSummary()
  ])
  const user = normalizeUser(currentUser || initialUser, permissionSummary)
  setCurrentUserCache(user)
  setPermissionSummaryCache(permissionSummary || {})

  return {
    ...loginResult,
    accessToken,
    currentUser: user,
    permissionSummary: permissionSummary || {}
  }
}

function normalizeUser(user, permissionSummary) {
  const roleCodes = permissionSummary && Array.isArray(permissionSummary.roleList)
    ? permissionSummary.roleList
    : (Array.isArray(user.roleCodes) ? user.roleCodes : (Array.isArray(user.roleList) ? user.roleList : []))

  return {
    ...user,
    id: user.id || user.userId || 0,
    employeeNo: user.employeeNo || user.employee_no || '',
    roleCodes
  }
}
