import { httpClient, unwrapResponse } from '@/api/http';
import type { DailyReport, DailyReportSavePayload, WeeklyReport, WorkPlan, WorkResult } from '@/types/api';

export interface WorkPlanSavePayload {
  id?: number;
  planNo: string;
  userId: number;
  employeeNo: string;
  divisionId?: number;
  officeId?: number;
  planDate: string;
  workType: string;
  planContent: string;
  planStatus: number;
}

export interface WorkResultSavePayload {
  id?: number;
  resultNo: string;
  planId: number;
  userId: number;
  employeeNo: string;
  divisionId?: number;
  officeId?: number;
  resultDate: string;
  actualContent: string;
  completionStatus: number;
  auditStatus: number;
}

export function fetchMyWorkPlans() {
  return unwrapResponse<WorkPlan[]>(httpClient.get('/api/v1/work-plan/my-list'));
}

export function fetchPendingPlans() {
  return unwrapResponse<WorkPlan[]>(httpClient.get('/api/v1/work-plan/pending-approve'));
}

export function saveWorkPlan(payload: WorkPlanSavePayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/work-plan/save', payload));
}

export function approveWorkPlan(planId: number, approveResult: number, rejectReason?: string) {
  return unwrapResponse<{ success: boolean }>(
    httpClient.post('/api/v1/work-plan/approve', { planId, approveResult, rejectReason }),
  );
}

export function fetchMyWorkResults() {
  return unwrapResponse<WorkResult[]>(httpClient.get('/api/v1/work-result/my-list'));
}

export function fetchPendingResults() {
  return unwrapResponse<WorkResult[]>(httpClient.get('/api/v1/work-result/pending-audit'));
}

export function saveWorkResult(payload: WorkResultSavePayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/work-result/save', payload));
}

export function auditWorkResult(resultId: number, auditResult: number, auditRemark?: string) {
  return unwrapResponse<{ success: boolean }>(
    httpClient.post('/api/v1/work-result/audit', { resultId, auditResult, auditRemark }),
  );
}

export function fetchMyDailyReports() {
  return unwrapResponse<DailyReport[]>(httpClient.get('/api/v1/daily-report/my-list'));
}

export function saveDailyReport(payload: DailyReportSavePayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/daily-report/save', payload));
}

export function deleteDailyReport(id: number) {
  return unwrapResponse<{ success: boolean }>(httpClient.delete(`/api/v1/daily-report/delete/${id}`));
}

export function fetchMyWeeklyReports() {
  return unwrapResponse<WeeklyReport[]>(httpClient.get('/api/v1/weekly-report/my-list'));
}
