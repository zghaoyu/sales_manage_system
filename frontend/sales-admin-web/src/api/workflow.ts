import { httpClient, unwrapResponse } from '@/api/http';
import type { ApprovalFlowConfig, ApprovalTask } from '@/types/api';

export function fetchApprovalFlowConfigs() {
  return unwrapResponse<ApprovalFlowConfig[]>(httpClient.get('/api/v1/approval-flow/config/list'));
}

export function fetchMyPendingApprovalTasks() {
  return unwrapResponse<ApprovalTask[]>(httpClient.get('/api/v1/approval/task/my-pending'));
}

export function fetchMyDoneApprovalTasks() {
  return unwrapResponse<ApprovalTask[]>(httpClient.get('/api/v1/approval/task/my-done'));
}
