import { httpClient, unwrapResponse } from '@/api/http';
import type { Indicator, IndicatorCategory, MonthlyTarget, PageResult } from '@/types/api';

export interface MonthlyTargetQueryParams {
  periodCode?: string;
  divisionId?: number;
  officeId?: number;
  userId?: number;
  indicatorId?: number;
  auditStatus?: number;
  pageNo?: number;
  pageSize?: number;
}

/**
 * 查询指标分类树。
 *
 * @returns 指标分类树
 */
export function fetchIndicatorCategories() {
  return unwrapResponse<IndicatorCategory[]>(httpClient.get('/api/v1/indicator/category/tree'));
}

/**
 * 查询指标库列表。
 *
 * @returns 指标列表
 */
export function fetchIndicators() {
  return unwrapResponse<Indicator[]>(httpClient.get('/api/v1/indicator/list'));
}

/**
 * 查询月度目标列表。
 *
 * @returns 月度目标列表
 */
export async function fetchMonthlyTargets(params: MonthlyTargetQueryParams = {}) {
  const page = await unwrapResponse<PageResult<MonthlyTarget>>(
    httpClient.get('/api/v1/target/monthly/list', {
      params: {
        pageNo: 1,
        pageSize: 100,
        ...params,
      },
    }),
  );
  return page.records || [];
}
