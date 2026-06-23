import { request } from '../utils/request'

/**
 * 查询我的月度目标。
 *
 * @returns {Promise<Array<object>>} 月度目标列表。
 */
export function fetchMyMonthlyTargets() {
  return request({
    url: '/api/v1/target/monthly/my'
  })
}

/**
 * 查询月度目标列表。
 *
 * @param {object} query 查询条件。
 * @returns {Promise<object>} 分页目标列表。
 */
export function fetchMonthlyTargets(query = {}) {
  return request({
    url: '/api/v1/target/monthly/list',
    data: query
  })
}

/**
 * 查询指标列表。
 *
 * @returns {Promise<Array<object>>} 指标列表。
 */
export function fetchIndicators() {
  return request({
    url: '/api/v1/target/indicators'
  })
}
