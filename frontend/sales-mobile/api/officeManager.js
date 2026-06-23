import { request } from '../utils/request'

/**
 * 查询办事处经理首页。
 *
 * @returns {Promise<object>} 办事处驾驶舱统计。
 */
export function fetchOfficeManagerDashboard() {
  return request({
    url: '/api/v1/office-manager/dashboard'
  })
}

/**
 * 查询团队成员。
 *
 * @returns {Promise<Array<object>>} 团队成员列表。
 */
export function fetchTeamMembers() {
  return request({
    url: '/api/v1/office-manager/team-members'
  })
}

/**
 * 查询待审核计划。
 *
 * @returns {Promise<Array<object>>} 待审核计划列表。
 */
export function fetchPendingPlans() {
  return request({
    url: '/api/v1/work-plan/pending-approve'
  })
}

/**
 * 审核工作计划。
 *
 * @param {number} planId 计划ID。
 * @param {number} approveResult 1=通过，2=驳回。
 * @param {string} rejectReason 驳回原因。
 * @returns {Promise<object>} 审核结果。
 */
export function approveWorkPlan(planId, approveResult, rejectReason = '') {
  return request({
    url: '/api/v1/work-plan/approve',
    method: 'POST',
    data: { planId, approveResult, rejectReason }
  })
}

export function fetchPendingPlanChanges() {
  return request({
    url: '/api/v1/work-plan/change/pending-approve'
  })
}

export function approveWorkPlanChange(changeId, approveResult, rejectReason = '') {
  return request({
    url: '/api/v1/work-plan/change/approve',
    method: 'POST',
    data: { changeId, approveResult, rejectReason }
  })
}

/**
 * 查询待审核工作结果。
 *
 * @returns {Promise<Array<object>>} 待审核结果列表。
 */
export function fetchPendingResults() {
  return request({
    url: '/api/v1/work-result/pending-audit'
  })
}

/**
 * 审核工作结果。
 *
 * @param {number} resultId 结果ID。
 * @param {number} auditResult 1=通过，2=驳回。
 * @param {string} auditRemark 审核备注。
 * @returns {Promise<object>} 审核结果。
 */
export function auditWorkResult(resultId, auditResult, auditRemark = '') {
  return request({
    url: '/api/v1/work-result/audit',
    method: 'POST',
    data: { resultId, auditResult, auditRemark }
  })
}
