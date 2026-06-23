import { defineStore } from 'pinia';

import { fetchCurrentUser, fetchPermissionSummary, loginByFeishuCode, loginBySms, logout } from '@/api/auth';
import { adminMenuRegistry, type AdminMenuItem } from '@/permissions/menu';
import type { CurrentUser, PermissionSummary } from '@/types/api';

const ACCESS_TOKEN_KEY = 'xj-spm-access-token';
const REFRESH_TOKEN_KEY = 'xj-spm-refresh-token';

interface AuthState {
  accessToken: string;
  refreshToken: string;
  currentUser: CurrentUser | null;
  permissionSummary: PermissionSummary | null;
  permissionLoaded: boolean;
  permissionLoadError: string;
}

function filterAuthorizedMenus(menus: AdminMenuItem[], menuCodes: string[]): AdminMenuItem[] {
  const granted = new Set(menuCodes);
  return menus.reduce<AdminMenuItem[]>((result, item) => {
    const children = item.children ? filterAuthorizedMenus(item.children, menuCodes) : undefined;
    if (!granted.has(item.code) && (!children || children.length === 0)) {
      return result;
    }
    result.push({ ...item, children });
    return result;
  }, []);
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    accessToken: localStorage.getItem(ACCESS_TOKEN_KEY) || '',
    refreshToken: localStorage.getItem(REFRESH_TOKEN_KEY) || '',
    currentUser: null,
    permissionSummary: null,
    permissionLoaded: false,
    permissionLoadError: '',
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.accessToken),
    menuCodes: (state) => state.permissionSummary?.menuCodes || [],
    buttonCodes: (state) => state.permissionSummary?.buttonCodes || [],
    apiPermissions: (state) => state.permissionSummary?.apiPermissions || [],
    authorizedMenus: (state) => filterAuthorizedMenus(adminMenuRegistry, state.permissionSummary?.menuCodes || []),
    firstAuthorizedPath(): string {
      const firstMenu = this.authorizedMenus[0];
      if (!firstMenu) {
        return '/forbidden';
      }
      return firstMenu.children?.[0]?.path || firstMenu.path;
    },
    hasMenu: (state) => (menuCode: string) => {
      return Boolean(state.permissionSummary?.menuCodes.includes(menuCode));
    },
    hasPermission: (state) => (permissionCode: string) => {
      const buttons = state.permissionSummary?.buttonCodes || [];
      const apis = state.permissionSummary?.apiPermissions || [];
      return buttons.includes(permissionCode) || apis.includes(permissionCode);
    },
  },
  actions: {
    /**
     * 完成短信登录并持久化 token。
     *
     * @param mobile 手机号
     * @param code 验证码
     * @returns 当前用户信息
     */
    async loginWithSms(mobile: string, code: string) {
      const loginResult = await loginBySms(mobile, code);
      return this.applyLoginResult(loginResult);
    },
    async loginWithFeishuCode(code: string) {
      const loginResult = await loginByFeishuCode(code);
      return this.applyLoginResult(loginResult);
    },
    async applyLoginResult(loginResult: Awaited<ReturnType<typeof loginBySms>>) {
      const currentUser = loginResult.user || loginResult.currentUser;
      if (!currentUser) {
        throw new Error('登录响应缺少当前用户信息');
      }
      this.accessToken = loginResult.accessToken;
      this.refreshToken = loginResult.refreshToken;
      this.currentUser = currentUser;
      localStorage.setItem(ACCESS_TOKEN_KEY, loginResult.accessToken);
      localStorage.setItem(REFRESH_TOKEN_KEY, loginResult.refreshToken);
      try {
        await this.hydratePermissions(true);
      } catch (error) {
        this.clearSession();
        throw error;
      }
      return currentUser;
    },
    /**
     * 刷新当前用户信息。token 已存在时，页面刷新后会调用该方法恢复顶部栏状态。
     *
     * @returns 当前用户信息
     */
    async hydrateCurrentUser() {
      if (!this.accessToken || this.currentUser) {
        return this.currentUser;
      }
      this.currentUser = await fetchCurrentUser();
      return this.currentUser;
    },
    /**
     * 刷新当前用户权限摘要。
     *
     * @param force 是否强制重新请求
     * @returns 当前用户权限摘要
     */
    async hydratePermissions(force = false) {
      if (!this.accessToken) {
        return null;
      }
      if (this.permissionLoaded && !force) {
        return this.permissionSummary;
      }
      try {
        this.permissionSummary = await fetchPermissionSummary();
        if (this.currentUser) {
          this.currentUser = {
            ...this.currentUser,
            roleCodes: this.permissionSummary.roleList || [],
            dataScope: this.permissionSummary.dataScope,
          };
        }
        this.permissionLoaded = true;
        this.permissionLoadError = '';
        return this.permissionSummary;
      } catch (error) {
        this.permissionSummary = null;
        this.permissionLoaded = false;
        this.permissionLoadError = error instanceof Error ? error.message : '权限加载失败';
        throw error;
      }
    },
    /**
     * 退出登录并清除本地会话。
     *
     * @returns void
     */
    async logout() {
      if (this.accessToken) {
        await logout().catch(() => undefined);
      }
      this.clearSession();
    },
    /**
     * 清理 token 和用户信息。该方法也会被 401 拦截器调用。
     *
     * @returns void
     */
    clearSession() {
      this.accessToken = '';
      this.refreshToken = '';
      this.currentUser = null;
      this.permissionSummary = null;
      this.permissionLoaded = false;
      this.permissionLoadError = '';
      localStorage.removeItem(ACCESS_TOKEN_KEY);
      localStorage.removeItem(REFRESH_TOKEN_KEY);
    },
  },
});
