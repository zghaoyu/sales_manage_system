import { httpClient, unwrapResponse } from '@/api/http';
import type { CurrentUser, LoginResponse, PermissionSummary } from '@/types/api';

/**
 * 发送短信验证码。开发种子数据环境中验证码由后端骨架固定为 123456。
 *
 * @param mobile 手机号
 * @returns 验证码有效期等提示信息
 */
export function sendSmsCode(mobile: string) {
  return unwrapResponse<{ expireSeconds: number }>(
    httpClient.post('/api/v1/auth/sms/send-code', {
      mobile,
      scene: 'LOGIN',
    }),
  );
}

/**
 * 使用手机号验证码登录 PC Web 管理端。
 *
 * @param mobile 手机号
 * @param code 验证码
 * @returns token 和当前用户信息
 */
export function loginBySms(mobile: string, code: string) {
  return unwrapResponse<LoginResponse>(
    httpClient.post('/api/v1/auth/sms/login', {
      mobile,
      code,
      deviceType: 'PC',
    }),
  );
}

export function loginByFeishuCode(code: string) {
  return unwrapResponse<LoginResponse>(
    httpClient.post('/api/v1/auth/feishu/login', {
      code,
      deviceType: 'PC',
    }),
  );
}

/**
 * 获取当前登录用户，用于刷新页面后的会话恢复。
 *
 * @returns 当前用户摘要
 */
export function fetchCurrentUser() {
  return unwrapResponse<CurrentUser>(httpClient.get('/api/v1/auth/current-user'));
}

/**
 * 查询当前用户权限摘要，用于动态菜单和按钮显隐。
 *
 * @returns 当前用户权限摘要
 */
export function fetchPermissionSummary() {
  return unwrapResponse<PermissionSummary>(httpClient.get('/api/v1/auth/permission-summary'));
}

/**
 * 退出当前登录会话。
 *
 * @returns 退出结果
 */
export function logout() {
  return unwrapResponse<null>(httpClient.post('/api/v1/auth/logout'));
}
