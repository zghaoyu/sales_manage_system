import axios, { type AxiosError, type AxiosInstance } from 'axios';
import { ElMessage } from 'element-plus';

import router from '@/router';
import { useAuthStore } from '@/stores/auth';
import type { ApiResponse } from '@/types/api';

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';
const AUTH_MESSAGE_INTERVAL_MS = 2500;

let lastUnauthorizedNoticeAt = 0;
let lastForbiddenNoticeAt = 0;
let redirectingToLogin = false;

export const httpClient: AxiosInstance = axios.create({
  baseURL: apiBaseUrl,
  timeout: 10000,
});

httpClient.interceptors.request.use((config) => {
  const authStore = useAuthStore();
  if (authStore.accessToken) {
    config.headers.Authorization = `Bearer ${authStore.accessToken}`;
  }
  return config;
});

function noticeOnce(status: 401 | 403, message: string) {
  const now = Date.now();
  if (status === 401) {
    if (now - lastUnauthorizedNoticeAt < AUTH_MESSAGE_INTERVAL_MS) {
      return;
    }
    lastUnauthorizedNoticeAt = now;
  }
  if (status === 403) {
    if (now - lastForbiddenNoticeAt < AUTH_MESSAGE_INTERVAL_MS) {
      return;
    }
    lastForbiddenNoticeAt = now;
  }
  ElMessage.error(message);
}

function isApiAxiosError(error: unknown): error is AxiosError<ApiResponse<unknown>> {
  return axios.isAxiosError(error);
}

export function getHttpStatus(error: unknown) {
  return axios.isAxiosError<ApiResponse<unknown>>(error) ? error.response?.status : undefined;
}

export function getErrorMessage(error: unknown, fallback = '网络请求失败') {
  if (axios.isAxiosError<ApiResponse<unknown>>(error)) {
    return error.response?.data?.message || error.message || fallback;
  }
  return error instanceof Error ? error.message : fallback;
}

httpClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiResponse<unknown>>) => {
    if (error.response?.status === 401) {
      const authStore = useAuthStore();
      authStore.clearSession();
      noticeOnce(401, '登录已失效，请重新登录');
      if (router.currentRoute.value.name !== 'login' && !redirectingToLogin) {
        redirectingToLogin = true;
        void router
          .replace({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
          .finally(() => {
            redirectingToLogin = false;
          });
      }
    }
    if (error.response?.status === 403) {
      noticeOnce(403, '当前账号无权访问该接口，请切换有权限账号或联系管理员');
    }
    return Promise.reject(error);
  },
);

/**
 * 读取统一响应的 data 字段，并在业务错误时抛出可读消息。
 *
 * @param request Axios 请求 Promise
 * @returns 后端 data 字段
 * @throws 当 code 非 0 或网络请求失败时抛出错误
 */
export async function unwrapResponse<T>(request: Promise<{ data: ApiResponse<T> }>): Promise<T> {
  try {
    const response = await request;
    if (response.data.code !== 0) {
      throw new Error(response.data.message || '接口返回异常');
    }
    return response.data.data;
  } catch (error) {
    if (isApiAxiosError(error) && (error.response?.status === 401 || error.response?.status === 403)) {
      throw error;
    }
    const message = isApiAxiosError(error)
      ? error.response?.data?.message || error.message || '网络请求失败'
      : error instanceof Error ? error.message : '网络请求失败';
    ElMessage.error(message);
    throw error;
  }
}
