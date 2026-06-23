import { request } from '../utils/request'

/**
 * 查询销售主任首页。
 *
 * @returns {Promise<object>} 销售主任工作台统计。
 */
export function fetchSalesDirectorDashboard() {
  return request({
    url: '/api/v1/sales-director/dashboard'
  })
}

/**
 * 查询我的工作计划。
 *
 * @param {object} query 查询条件。
 * @returns {Promise<Array<object>>} 工作计划列表。
 */
export function fetchMyWorkPlans(query = {}) {
  return request({
    url: '/api/v1/work-plan/my-list',
    data: query
  })
}

export function fetchWorkPlanDetail(id) {
  return request({
    url: `/api/v1/work-plan/detail/${id}`
  })
}

/**
 * 查询我的工作结果。
 *
 * @param {object} query 查询条件。
 * @returns {Promise<Array<object>>} 工作结果列表。
 */
export function fetchMyWorkResults(query = {}) {
  return request({
    url: '/api/v1/work-result/my-list',
    data: query
  })
}

export function fetchWorkResultDetail(id) {
  return request({
    url: `/api/v1/work-result/detail/${id}`
  })
}

/**
 * 查询我的日报。
 *
 * @param {object} query 查询条件。
 * @returns {Promise<Array<object>>} 日报列表。
 */
export function fetchMyDailyReports(query = {}) {
  return request({
    url: '/api/v1/daily-report/my-list',
    data: query
  })
}

export function fetchMyWeeklyReports(query = {}) {
  return request({
    url: '/api/v1/weekly-report/my-list',
    data: query
  })
}

export function fetchMyWorkPlanChanges(query = {}) {
  return request({
    url: '/api/v1/work-plan/change/my-list',
    data: query
  })
}

/**
 * 保存工作计划。
 *
 * @param {object} payload 工作计划保存请求。
 * @returns {Promise<object>} 保存后的 ID。
 */
export function saveWorkPlan(payload) {
  return request({
    url: '/api/v1/work-plan/save',
    method: 'POST',
    data: payload
  })
}

export function applyWorkPlanChange(payload) {
  return request({
    url: '/api/v1/work-plan/change/apply',
    method: 'POST',
    data: payload
  })
}

/**
 * 保存工作结果。
 *
 * @param {object} payload 工作结果保存请求。
 * @returns {Promise<object>} 保存后的 ID。
 */
export function saveWorkResult(payload) {
  return request({
    url: '/api/v1/work-result/save',
    method: 'POST',
    data: payload
  })
}

/**
 * 保存日报。
 *
 * @param {object} payload 日报保存请求。
 * @returns {Promise<object>} 保存后的 ID。
 */
export function saveDailyReport(payload) {
  return request({
    url: '/api/v1/daily-report/save',
    method: 'POST',
    data: payload
  })
}

export function saveWeeklyReport(payload) {
  return request({
    url: '/api/v1/weekly-report/save',
    method: 'POST',
    data: payload
  })
}
